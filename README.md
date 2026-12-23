# Struts 7 Product Catalog Demo

A small but complete **product catalog** web application built with **Apache Struts 7** on the Jakarta EE 11
namespace. It has list, search, create, edit and delete screens built with JSP, the Struts tags and Bootstrap 5.3.
It is meant for learning: each main Struts feature appears at least once, and the JavaDoc and comments say
where.

![Product list](docs/screenshots/product-list.png)

## Stack

| Layer | Technology | Version |
|---|---|---|
| Language | Java (built and tested with JDK 21 LTS, also runs on JDK 25) | 21 |
| Web framework | Apache Struts (`struts2-core`, Convention, JSON and JUnit plugins) | 7.5.1 |
| Servlet API | Jakarta Servlet / Jakarta Pages (JSP) | 6.1 / 4.0 |
| Servlet container | Eclipse Jetty, embedded through `jetty-ee11-maven-plugin` (`mvn jetty:run`) | 12.1.16 |
| Persistence | Jakarta Persistence with Hibernate ORM | 3.2 / 7.4.18.Final |
| Database | H2 in memory (default), PostgreSQL through a profile (tested with PostgreSQL 18) | 2.6.260 / driver 42.7.15 |
| UI | Bootstrap and Bootstrap Icons as WebJars, plain JavaScript (`fetch`) | 5.3.8 / 1.13.2 |
| Logging | Log4j 2 (Struts uses its API; Jetty and Hibernate are routed to it) | 2.26.1 |
| Tests | JUnit Jupiter, Struts JUnit plugin (with Spring's servlet mocks), `java.net.http` integration tests | 6.1.3 |
| Build | Maven: compiler, Surefire, Failsafe, WAR plugins | 3.9.11 |

The versions are the latest stable releases on Maven Central as of December 2026.

## Quick start

You need JDK 21 or newer and Maven 3.9 or newer. You do not need to install a database or a servlet container.

```bash
git clone https://github.com/debajyoti-nath-eng/Struts-7-Product-Catalog-Demo.git
cd Struts-7-Product-Catalog-Demo
mvn jetty:run
```

Open <http://localhost:8081/>. Port 8081 is the default because 8080 is often taken (by Jenkins, for example).
Choose another one with `-Djetty.port=8090`. Press `Ctrl+C` to stop.

To build, run all tests, start the application and run the HTTP integration tests against it:

```bash
mvn verify
```

This also produces `target/struts7-product-catalog.war`, which you can deploy to any Jakarta EE 11 servlet
container (Tomcat 11, Jetty 12 ee11 and others).

### Running against PostgreSQL

The `postgres` profile reads the connection from environment variables, so that no password is ever stored
in the project:

| Variable | Default |
|---|---|
| `CATALOG_DB_URL` | `jdbc:postgresql://localhost:5432/testdb` |
| `CATALOG_DB_USER` | `testuser` |
| `CATALOG_DB_PASSWORD` | none, required |

```powershell
$env:CATALOG_DB_PASSWORD = Read-Host "PostgreSQL password"
mvn -Ppostgres jetty:run
```

With PostgreSQL the schema is created or updated, never dropped. Every table name starts with `catalog_`. The
sample data is loaded only if there are no categories yet.

## What the application does

| Screen | URL | Notes |
|---|---|---|
| Product list | `/products/list` | Search by name or SKU, filter by category, sortable columns, page size, pagination |
| Product details | `/products/view?id=1` | Picture, stock value, delete dialog |
| New / edit product | `/products/edit`, `/products/edit?id=1` | Validation messages next to each field, image upload |
| Categories | `/categories` | Add a category, delete one that has no products |
| Dashboard | `/dashboard` | Totals rendered on the server; table and live search loaded from the JSON API with `fetch()` |
| JSON API | `/api/products?q=&categoryId=&page=&size=`, `/api/stats` | Produced by the `struts2-json-plugin` |

Use the language menu to switch between English, French and German.

| | |
|---|---|
| ![Validation messages](docs/screenshots/product-form-validation.png) | ![Product details](docs/screenshots/product-view.png) |
| ![Dashboard](docs/screenshots/dashboard.png) | ![French list filtered by category](docs/screenshots/product-list-fr.png) |

![Categories](docs/screenshots/categories.png)

## API Documentation

- [Solution architecture](docs/ARCHITECTURE.md)
- [Business architecture](docs/BUSINESS.md)
- [API architecture](docs/API_ARCHITECTURE.md)
- [API business document](docs/API_BUSINESS.md)

## Struts features and where to find them

| Feature | Where |
|---|---|
| XML configuration: packages, namespaces, actions, method mapping (`input` / `save`), `default-action-ref` | [`struts.xml`](src/main/resources/struts.xml) |
| Convention plugin: actions found by package (`actions`) and class name; `@Action`, `@Namespace`, `@Result`, `@InterceptorRef` | [`actions/`](src/main/java/com/example/catalog/actions) |
| Interceptor stacks built on `defaultStack`, with parameters | `catalogStack`, `catalogSecureStack` in `struts.xml` |
| Custom interceptor with a `PreResultListener` (response header, request attribute, slow-action log) | [`RequestTimingInterceptor`](src/main/java/com/example/catalog/web/interceptor/RequestTimingInterceptor.java) |
| XML validation: `requiredstring`, `stringlength`, `required`, `int`, `fieldexpression`, non-field `expression` | [`ProductFormAction-save-validation.xml`](src/main/resources/com/example/catalog/web/products/ProductFormAction-save-validation.xml) |
| Annotation validation: `@Validations`, `@RequiredStringValidator`, `@StringLengthFieldValidator`, `@SkipValidation` | [`CategoriesAction`](src/main/java/com/example/catalog/actions/CategoriesAction.java) |
| Programmatic validation: `validateSave()` (unique SKU) | [`ProductFormAction`](src/main/java/com/example/catalog/web/products/ProductFormAction.java) |
| Type conversion: custom `StrutsTypeConverter`s registered globally (`Sku` value object, ISO `LocalDate`, locale-independent `BigDecimal`); conversion errors from `invalid.fieldvalue.*` keys | [`web/conversion/`](src/main/java/com/example/catalog/web/conversion), [`struts-conversion.properties`](src/main/resources/struts-conversion.properties) |
| i18n: global resource bundles, `getText`, `<s:text>` with parameters, `request_locale`, number and date formats | [`messages*.properties`](src/main/resources/messages.properties) |
| Struts tags: `form`, `textfield`, `textarea`, `select`, `checkbox`, `file`, `hidden`, `token`, `fielderror`, `iterator`, `if/else`, `url`, `param`, `set`, `text`, `property`, `date`, `webjar` | [`WEB-INF/jsp`](src/main/webapp/WEB-INF/jsp), [`WEB-INF/content`](src/main/webapp/WEB-INF/content) |
| File upload: `UploadedFilesAware`, `actionFileUpload` interceptor with allowed types, extensions and size | `ProductFormAction`, `struts.xml` |
| Results: `dispatcher`, `redirect`, `redirectAction`, `stream`, `json` | `struts.xml`, `ProductImageAction`, `actions/api` |
| Exception mapping: global mappings to `notFound` (404), `stale` (409, optimistic locking) and `error` (500) | `struts.xml`, [`WEB-INF/jsp/errors`](src/main/webapp/WEB-INF/jsp/errors) |
| CSRF protection: `<s:token/>` + `token` interceptor (`invalid.token` result, 403) | forms, `catalogSecureStack` |
| HTTP method restriction: `@HttpPost`, `@HttpGet` (`bad-request` result, 405) | `ProductDeleteAction`, `ProductFormAction.save`, `CategoriesAction` |
| Flash messages across redirects (post/redirect/get): `store` interceptor in `AUTOMATIC` mode | `struts.xml`, [`header.jspf`](src/main/webapp/WEB-INF/jsp/common/header.jspf) |
| Struts 7 security defaults: `@StrutsParameter` on every bindable setter (`depth = 1` for `product.*`), OGNL allowlist, CSP / COOP / fetch-metadata interceptors | the actions, `struts.xml` |
| WebJars served by Struts 7 under `/static/webjars/**`, resolved with `<s:webjar path="bootstrap/css/bootstrap.min.css"/>` | `header.jspf` |

### Request flow of "save product"

```
POST /products/save (multipart/form-data)
  requestTiming      custom interceptor: starts the clock
  store              flash messages (AUTOMATIC)
  httpMethod         @HttpPost, otherwise "bad-request" (405)
  token              CSRF check, otherwise "invalid.token" (403)
  defaultStack:
    exception        maps exceptions to global results
    i18n             request_locale / session locale
    prepare          ProductFormAction.prepare(): loads the category list
    actionFileUpload checks type, extension and size, then calls withUploadedFiles()
    params           binds product.*, categoryId, ... (@StrutsParameter only)
    conversionError  SkuConverter / DecimalConverter / IsoLocalDateConverter failures become field errors
    validation       ProductFormAction-save-validation.xml, then validateSave()
    workflow         any error: result "input" (the form again)
  ProductFormAction.save()  ->  "success"  ->  redirectAction to /products/view?id=..
```

## Project layout

```
src/main/java/com/example/catalog
├── model/            JPA entities (Product, Category, ProductImage), Sku value object + AttributeConverter
├── service/          ProductService (Criteria API search, paging), CategoryService, Page, exceptions
├── config/           AppContext (singletons), Database (H2 / PostgreSQL), DataSeeder, AppContextListener
├── web/
│   ├── products/     XML-configured actions: list, view, edit/save, delete, image
│   ├── conversion/   Struts type converters
│   └── interceptor/  RequestTimingInterceptor
└── actions/          Convention-plugin actions: CategoriesAction, DashboardAction, api/ (JSON)
src/main/resources
├── struts.xml, struts-conversion.properties, messages*.properties, log4j2.xml
├── META-INF/persistence.xml
└── com/example/catalog/web/products/ProductFormAction-save-validation.xml
src/main/webapp
├── WEB-INF/web.xml
├── WEB-INF/jsp/      products/*.jsp, errors/*.jsp, common/*.jspf (layout, delete dialog)
├── WEB-INF/content/  Convention-plugin results (categories.jsp, dashboard.jsp)
└── assets/           app.css, app.js, dashboard.js
src/test/java/com/example/catalog
├── service/, config/, web/ConvertersTest   JUnit Jupiter unit tests on private H2 databases
├── web/StrutsActionsTest                   the real Struts configuration on mock servlet objects
└── it/CatalogIT                            HTTP tests against Jetty, run by Failsafe in mvn verify
```

## Tests

`mvn verify` runs:

* **61 unit tests** (Surefire): services against a private in-memory H2 database each, converters, paging, and
  `StrutsActionsTest`. That class extends the Struts JUnit plugin's `StrutsJUnit4TestCase` but runs on JUnit
  Jupiter, calling its `setUp()`/`tearDown()` from `@BeforeEach`/`@AfterEach`. It runs the actual
  `struts.xml`, Convention mappings, interceptor stacks, validation, conversion, CSRF and exception mappings,
  with the OGNL allowlist switched on as in production.
* **8 integration tests** (Failsafe): `jetty:start` launches the application on port 18081 in the
  `pre-integration-test` phase. `CatalogIT` then drives it over HTTP with a multipart image upload, token replay,
  flash messages, the 403/404/405 pages, i18n and the JSON endpoints.

## Notes

* Actions get their services from a small `AppContext` holder, started by a `ServletContextListener`.
  A larger application would use the Struts Spring or CDI plugin instead.
* `struts.devMode` is off: Struts 7 switches parameter annotations off in dev mode, and this demo wants the
  production behaviour.
* Hibernate's built-in connection pool is fine for a demo. Use a real pool (HikariCP, Agroal) or a container
  `DataSource` in production.
* Struts 7.5.1 depends on Apache Commons FileUpload 2.0.0-M5, a milestone release, for multipart parsing.

## License

[MIT](LICENSE)
