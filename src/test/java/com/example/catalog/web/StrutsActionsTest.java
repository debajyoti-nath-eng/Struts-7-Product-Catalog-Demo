package com.example.catalog.web;

import com.example.catalog.TestDatabase;
import com.example.catalog.actions.CategoriesAction;
import com.example.catalog.config.AppContext;
import com.example.catalog.model.Product;
import com.example.catalog.web.interceptor.RequestTimingInterceptor;
import com.example.catalog.web.products.ProductFormAction;
import com.example.catalog.web.products.ProductListAction;
import org.apache.struts2.ActionProxy;
import org.apache.struts2.ActionSupport;
import org.apache.struts2.junit.StrutsJUnit4TestCase;
import org.apache.struts2.util.TokenHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the real Struts configuration (struts.xml, the Convention plugin, interceptor stacks, validation,
 * conversion, exception mappings) against mock servlet objects, using the struts2-junit-plugin's
 * {@link StrutsJUnit4TestCase} from JUnit Jupiter: its JUnit 4 {@code @Before}/{@code @After} methods are called
 * from {@code @BeforeEach}/{@code @AfterEach}.
 */
class StrutsActionsTest extends StrutsJUnit4TestCase<Object> {

    private static final String TOKEN = "test-token";

    @BeforeEach
    void startStruts() throws Exception {
        TestDatabase.startAppContext();
        super.setUp();
    }

    @AfterEach
    void stopStruts() throws Exception {
        super.tearDown();
        AppContext.stop();
    }

    private boolean tokenInSession;

    /** Test with the same OGNL allowlist as production (the test harness switches it off by default). */
    @Override
    protected void initDispatcherParams() {
        super.initDispatcherParams();
        if (dispatcherInitParams == null) {
            dispatcherInitParams = new HashMap<>();
        }
        dispatcherInitParams.put("struts.allowlist.enable", "true");
    }

    /** Sends the CSRF token fields and puts the matching token in the session, as {@code <s:token/>} would. */
    private void withValidToken() {
        request.setParameter(TokenHelper.TOKEN_NAME_FIELD, "token");
        request.setParameter("token", TOKEN);
        tokenInSession = true;
    }

    /** Creates the action proxy; the session map only exists once the action context has been created. */
    @Override
    protected ActionProxy getActionProxy(String uri) {
        ActionProxy proxy = super.getActionProxy(uri);
        if (tokenInSession) {
            proxy.getInvocation().getInvocationContext().getSession()
                    .put(TokenHelper.buildTokenSessionAttributeName("token"), TOKEN);
        }
        return proxy;
    }

    private void post() {
        request.setMethod("POST");
    }

    private void validProductForm() {
        request.setParameter("product.sku", "tst-0001");
        request.setParameter("product.name", "Test product");
        request.setParameter("product.price", "12.50");
        request.setParameter("product.quantity", "7");
        request.setParameter("product.releaseDate", "2026-12-24");
        request.setParameter("product.active", "true");
        request.setParameter("categoryId", "1");
    }

    @Test
    @DisplayName("list: parameters are bound to @StrutsParameter setters and the dispatcher result renders list.jsp")
    void listSearchesAndForwardsToJsp() throws Exception {
        request.setParameter("q", "keyboard");
        request.setParameter("results", "ignored: no @StrutsParameter");
        ActionProxy proxy = getActionProxy("/products/list");

        String result = proxy.execute();

        assertEquals("success", result);
        ProductListAction action = (ProductListAction) proxy.getAction();
        assertEquals(1, action.getResults().getTotalElements());
        assertEquals("Mechanical Keyboard", action.getResults().getContent().getFirst().getName());
        assertEquals("/WEB-INF/jsp/products/list.jsp", response.getForwardedUrl());
    }

    @Test
    @DisplayName("custom interceptor sets the X-Response-Time header and request attribute")
    void timingInterceptor() throws Exception {
        getActionProxy("/products/list").execute();

        assertNotNull(response.getHeader(RequestTimingInterceptor.HEADER));
        assertNotNull(request.getAttribute(RequestTimingInterceptor.ATTRIBUTE));
    }

    @Test
    @DisplayName("save: XML validation, conversion errors and the expression validator send the user back to the form")
    void invalidProductReturnsInput() throws Exception {
        post();
        withValidToken();
        request.setParameter("product.sku", "not a sku");
        request.setParameter("product.name", "X");
        request.setParameter("product.price", "-1");
        request.setParameter("product.quantity", "lots");
        request.setParameter("product.active", "true");
        ActionProxy proxy = getActionProxy("/products/save");

        String result = proxy.execute();

        assertEquals("input", result);
        ProductFormAction action = (ProductFormAction) proxy.getAction();
        var errors = action.getFieldErrors();
        assertEquals(List.of("SKU must look like ABC-1234."), errors.get("product.sku"));
        assertEquals(List.of("Name must be between 3 and 120 characters."), errors.get("product.name"));
        assertEquals(List.of("Price must be greater than 0 and less than 1,000,000."), errors.get("product.price"));
        assertEquals(List.of("Quantity must be a whole number."), errors.get("product.quantity"));
        assertEquals(List.of("Choose a category."), errors.get("categoryId"));
        assertEquals("/WEB-INF/jsp/products/form.jsp", response.getForwardedUrl());
    }

    @Test
    @DisplayName("save: a duplicate SKU is caught by validateSave()")
    void duplicateSku() throws Exception {
        post();
        withValidToken();
        validProductForm();
        request.setParameter("product.sku", "ELE-1001");
        ActionProxy proxy = getActionProxy("/products/save");

        assertEquals("input", proxy.execute());
        assertEquals(List.of("SKU ELE-1001 is already used by another product."),
                ((ActionSupport) proxy.getAction()).getFieldErrors().get("product.sku"));
    }

    @Test
    @DisplayName("save: a business rule over two fields is a non-field (action) error")
    void activeWithoutStock() throws Exception {
        post();
        withValidToken();
        validProductForm();
        request.setParameter("product.quantity", "0");
        ActionProxy proxy = getActionProxy("/products/save");

        assertEquals("input", proxy.execute());
        assertTrue(((ActionSupport) proxy.getAction()).getActionErrors()
                .contains("A product with no stock cannot be active."));
    }

    @Test
    @DisplayName("save: valid data is converted (Sku, BigDecimal, LocalDate), stored, and redirected with a flash message")
    void validProductIsSavedAndRedirected() throws Exception {
        post();
        withValidToken();
        validProductForm();
        ActionProxy proxy = getActionProxy("/products/save");

        String result = proxy.execute();

        assertEquals("success", result);
        ProductFormAction action = (ProductFormAction) proxy.getAction();
        Product saved = AppContext.products().findById(action.getProduct().getId());
        assertEquals("TST-0001", saved.getSku().getValue());
        assertEquals("12.50", saved.getPrice().toPlainString());
        assertEquals("2026-12-24", saved.getReleaseDate().toString());
        assertTrue(action.getActionMessages().contains("Product \"Test product\" was created."));
        assertEquals("/products/view?id=" + saved.getId(), response.getRedirectedUrl());
    }

    @Test
    @DisplayName("save: DecimalConverter accepts a decimal comma whatever the locale")
    void decimalCommaInFrench() throws Exception {
        post();
        withValidToken();
        validProductForm();
        request.setParameter("request_locale", "fr");
        request.setParameter("product.price", "12,75");
        ActionProxy proxy = getActionProxy("/products/save");

        assertEquals("success", proxy.execute());
        assertEquals("12.75", ((ProductFormAction) proxy.getAction()).getProduct().getPrice().toPlainString());
    }

    @Test
    @DisplayName("save without a CSRF token returns the invalid.token result")
    void missingTokenIsRejected() throws Exception {
        post();
        validProductForm();

        assertEquals("invalid.token", getActionProxy("/products/save").execute());
        assertEquals(33, AppContext.products().count());
    }

    @Test
    @DisplayName("delete over GET is refused by the httpMethod interceptor (@HttpPost)")
    void deleteNeedsPost() throws Exception {
        request.setMethod("GET");
        withValidToken();
        request.setParameter("id", "1");

        assertEquals("bad-request", getActionProxy("/products/delete").execute());
        assertEquals(33, AppContext.products().count());
    }

    @Test
    @DisplayName("delete over POST with a token deletes and redirects to the list")
    void deleteWithToken() throws Exception {
        post();
        withValidToken();
        request.setParameter("id", "1");

        assertEquals("success", getActionProxy("/products/delete").execute());
        assertEquals(32, AppContext.products().count());
        assertEquals("/products/list", response.getRedirectedUrl());
    }

    @Test
    @DisplayName("exception mapping: an unknown product id gives the notFound global result")
    void unknownProductMapsToNotFound() throws Exception {
        request.setParameter("id", "9999");

        assertEquals("notFound", getActionProxy("/products/view").execute());
        assertEquals("/WEB-INF/jsp/errors/not-found.jsp", response.getForwardedUrl());
    }

    @Test
    @DisplayName("convention plugin + annotation validation: an empty category name returns input")
    void categoryAnnotationValidation() throws Exception {
        post();
        withValidToken();
        request.setParameter("name", "   ");
        ActionProxy proxy = getActionProxy("/categories-save");

        assertEquals("input", proxy.execute());
        assertEquals(List.of("Category name is required."),
                ((CategoriesAction) proxy.getAction()).getFieldErrors().get("name"));
        assertEquals("/WEB-INF/content/categories.jsp", response.getForwardedUrl());
    }

    @Test
    @DisplayName("convention plugin: a valid category is created and the user is redirected")
    void categoryIsCreated() throws Exception {
        post();
        withValidToken();
        request.setParameter("name", "Garden");

        assertEquals("success", getActionProxy("/categories-save").execute());
        assertTrue(AppContext.categories().nameTaken("garden"));
    }

    @Test
    @DisplayName("JSON plugin: /api/products renders the search result as JSON")
    void jsonEndpoint() throws Exception {
        request.setMethod("GET"); // @HttpGet
        request.setParameter("q", "ELE-1003");

        String json = executeAction("/api/products");

        assertTrue(json.startsWith("{"), json);
        assertTrue(json.contains("\"sku\":\"ELE-1003\""), json);
        assertTrue(json.contains("\"totalElements\":1"), json);
    }

    @Test
    @DisplayName("i18n: request_locale=fr switches the resource bundle")
    void frenchMessages() throws Exception {
        request.setParameter("request_locale", "fr");
        ActionProxy proxy = getActionProxy("/products/list");
        proxy.execute();

        assertEquals("Produits", ((ActionSupport) proxy.getAction()).getText("products.title"));
    }
}
