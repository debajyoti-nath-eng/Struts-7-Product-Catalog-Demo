package com.example.catalog.it;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end HTTP tests against the application running in Jetty. {@code mvn verify} starts Jetty on
 * {@code it.port} (pre-integration-test) and stops it afterwards; the base URL comes from {@code it.baseUrl}.
 */
class CatalogIT {

    private static final String BASE = System.getProperty("it.baseUrl", "http://localhost:18081");

    /** A 1x1 transparent PNG. */
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");

    private HttpClient client;

    @BeforeEach
    void newSession() {
        client = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return client.send(HttpRequest.newBuilder(URI.create(BASE + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postForm(String path, Map<String, String> fields)
            throws IOException, InterruptedException {
        StringBuilder body = new StringBuilder();
        fields.forEach((k, v) -> body.append(body.isEmpty() ? "" : "&")
                .append(java.net.URLEncoder.encode(k, StandardCharsets.UTF_8)).append('=')
                .append(java.net.URLEncoder.encode(v, StandardCharsets.UTF_8)));
        return client.send(HttpRequest.newBuilder(URI.create(BASE + path))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postMultipart(String path, Map<String, String> fields, String fileField,
                                               String fileName, String contentType, byte[] file)
            throws IOException, InterruptedException {
        String boundary = "----catalog" + UUID.randomUUID();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (Map.Entry<String, String> field : fields.entrySet()) {
            out.writeBytes(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + field.getKey()
                    + "\"\r\n\r\n" + field.getValue() + "\r\n").getBytes(StandardCharsets.UTF_8));
        }
        out.writeBytes(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + fileField
                + "\"; filename=\"" + fileName + "\"\r\nContent-Type: " + contentType + "\r\n\r\n")
                .getBytes(StandardCharsets.UTF_8));
        out.writeBytes(file);
        out.writeBytes(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return client.send(HttpRequest.newBuilder(URI.create(BASE + path))
                        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                        .POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray())).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static String token(String html) {
        Matcher m = Pattern.compile("name=\"token\" value=\"([^\"]+)\"").matcher(html);
        assertTrue(m.find(), "the page has a CSRF token");
        return m.group(1);
    }

    private static Map<String, String> productFields(String token, String sku, String name) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("struts.token.name", "token");
        fields.put("token", token);
        fields.put("product.sku", sku);
        fields.put("product.name", name);
        fields.put("categoryId", "2");
        fields.put("product.price", "42.00");
        fields.put("product.quantity", "12");
        fields.put("product.releaseDate", "2026-12-21");
        fields.put("product.active", "true");
        fields.put("__checkbox_product.active", "true");
        fields.put("product.description", "Created by CatalogIT");
        return fields;
    }

    @Test
    void rootRedirectsToTheProductList() throws Exception {
        HttpResponse<String> response = get("/");

        assertEquals(302, response.statusCode());
        assertTrue(response.headers().firstValue("Location").orElseThrow().endsWith("/products/list"));
    }

    @Test
    void listPageShowsSeedDataWithPaginationAndAssets() throws Exception {
        HttpResponse<String> response = get("/products/list?size=5&sort=price&dir=desc");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Standing Desk"));
        assertTrue(response.body().contains("class=\"pagination"));
        assertTrue(response.headers().firstValue("X-Response-Time").isPresent());
        Matcher css = Pattern.compile("href=\"(/static/webjars/bootstrap/[^\"]+\\.css)\"").matcher(response.body());
        assertTrue(css.find(), "the <s:webjar> tag resolved Bootstrap");
        assertEquals(200, get(css.group(1)).statusCode());
        assertEquals(200, get("/assets/js/app.js").statusCode());
    }

    @Test
    void searchAndI18n() throws Exception {
        HttpResponse<String> response = get("/products/list?q=espresso&request_locale=fr");

        assertTrue(response.body().contains("Espresso Machine"));
        assertTrue(response.body().contains("Produits"), "French bundle");
        assertTrue(response.body().contains("449,00 $"), "French number format");
    }

    @Test
    void createProductWithImageThenViewEditAndDelete() throws Exception {
        String sku = "ITT-" + (1000 + (int) (Math.random() * 8999));

        // create (multipart form with an image)
        String form = get("/products/edit").body();
        HttpResponse<String> created = postMultipart("/products/save", productFields(token(form), sku, "IT Lamp"),
                "image", "lamp.png", "image/png", PNG);
        assertEquals(302, created.statusCode(), created.body());
        String location = created.headers().firstValue("Location").orElseThrow();
        assertTrue(location.contains("/products/view?id="), location);
        String id = location.replaceAll(".*id=", "");

        // view: flash message carried over the redirect, image served by the stream result
        HttpResponse<String> view = get("/products/view?id=" + id);
        assertTrue(view.body().contains("id=\"flash-messages\""), "flash message after redirect");
        assertTrue(view.body().contains("IT Lamp&quot; was created."), "message text, HTML-escaped by <s:property>");
        HttpResponse<byte[]> image = client.send(
                HttpRequest.newBuilder(URI.create(BASE + "/products/image?id=" + id)).build(),
                HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, image.statusCode());
        assertEquals("image/png", image.headers().firstValue("Content-Type").orElseThrow());
        assertEquals(PNG.length, image.body().length);
        assertTrue(!get("/products/view?id=" + id).body().contains("id=\"flash-messages\""), "flash shown once");

        // the same token cannot be used twice
        HttpResponse<String> replay = postMultipart("/products/save", productFields(token(form), sku, "Again"),
                "image", "lamp.png", "image/png", PNG);
        assertEquals(403, replay.statusCode());

        // delete
        String viewPage = get("/products/view?id=" + id).body();
        HttpResponse<String> deleted = postForm("/products/delete",
                Map.of("struts.token.name", "token", "token", token(viewPage), "id", id));
        assertEquals(302, deleted.statusCode());
        assertEquals(404, get("/products/view?id=" + id).statusCode());
    }

    @Test
    void uploadOfANonImageIsRejected() throws Exception {
        String form = get("/products/edit").body();

        HttpResponse<String> response = postMultipart("/products/save",
                productFields(token(form), "TXT-0001", "Text file"), "image", "notes.txt", "text/plain",
                "hello".getBytes(StandardCharsets.UTF_8));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("is not an image"), response.body());
    }

    @Test
    void validationErrorsAreShownOnTheForm() throws Exception {
        String form = get("/products/edit").body();
        Map<String, String> fields = productFields(token(form), "bad", "");
        fields.put("product.price", "abc");

        HttpResponse<String> response = postForm("/products/save", fields);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("SKU must look like ABC-1234."));
        assertTrue(response.body().contains("Name is required."));
        assertTrue(response.body().contains("Price must be a number such as 19.99."));
        assertTrue(response.body().contains("value=\"bad\""), "the typed value is shown again");
    }

    @Test
    void securityResults() throws Exception {
        assertEquals(403, postForm("/products/delete", Map.of("id", "1")).statusCode(), "no CSRF token");
        assertEquals(405, get("/products/delete?id=1").statusCode(), "GET not allowed");
        assertEquals(404, get("/products/view?id=99999").statusCode(), "exception mapping");
    }

    @Test
    void jsonEndpointsAndConventionPages() throws Exception {
        HttpResponse<String> products = get("/api/products?q=ELE-1001");
        assertEquals(200, products.statusCode());
        assertTrue(products.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
        assertTrue(products.body().contains("\"sku\":\"ELE-1001\""), products.body());

        HttpResponse<String> stats = get("/api/stats");
        assertTrue(stats.body().startsWith("[") && stats.body().contains("\"category\":\"Books\""), stats.body());

        assertTrue(get("/dashboard").body().contains("id=\"statsTable\""));
        assertTrue(get("/categories").body().contains("id=\"categoryTable\""));
    }
}
