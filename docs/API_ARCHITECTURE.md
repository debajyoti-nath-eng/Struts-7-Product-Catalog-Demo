# Product Catalog API - Architecture

## 1. Purpose

The Product Catalog API exposes read-only catalog data for the dashboard and external JSON consumers. The API is
part of the Apache Struts 7 monolithic web application and uses the same service and persistence layers as the
JSP user interface.

## 2. API Surface

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/products` | `GET` | Search, filter, paginate and return product summaries |
| `/api/stats` | `GET` | Return product, unit and stock-value totals grouped by category |

Both endpoints require HTTP `GET`. The Struts JSON plugin serializes responses with `noCache=true`.

### 2.1 `GET /api/products`

Query parameters:

| Parameter | Type | Default | Behavior |
|---|---|---|---|
| `q` | string | empty | Case-insensitive search against product name and SKU |
| `categoryId` | integer | omitted | Restricts results to one category |
| `page` | integer | `1` | 1-based page number; values below 1 become 1 |
| `size` | integer | `10` | Page size; clamped to the range 1-100 |

Response:

```json
{
  "page": 1,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "items": [
    {
      "id": 1,
      "sku": "ELE-1001",
      "name": "Example Product",
      "category": "Electronics",
      "price": 149.99,
      "quantity": 25,
      "active": true
    }
  ]
}
```

`page` is adjusted to the last available page when a value beyond the result set is requested. `size=0` or
negative values are clamped to `1`; values above `100` are clamped to `100`.

### 2.2 `GET /api/stats`

Response:

```json
[
  {
    "categoryId": 1,
    "category": "Books",
    "products": 3,
    "units": 42,
    "stockValue": 1250.75
  }
]
```

The result contains every category, including categories with no products. A category with no products has
`products=0`, `units=0` and `stockValue=0`.

## 3. Component Architecture

```text
Browser or API Client
        |
        v
Jakarta Servlet Filter
StrutsPrepareAndExecuteFilter
        |
        v
Catalog Interceptor Stack
  - Request timing
  - I18n and parameter binding
  - Exception handling
        |
        v
Convention-mapped API Actions
  ProductsAction / StatsAction
        |
        v
ProductService / CategoryService
        |
        v
EntityManagerFactory / Jakarta Persistence
        |
        v
H2 (default) or PostgreSQL
```

### 3.1 Web and routing layer

- Apache Struts 7 handles HTTP routing and JSON rendering.
- `struts.xml` defines shared interceptor stacks, exception mappings and XML-mapped application actions.
- The Convention plugin discovers classes in `com.example.catalog.actions`; `...actions.api` maps to the `/api`
  namespace.
- `@HttpGet` rejects non-GET requests.
- The Struts JSON plugin serializes a response-root object or list directly.

### 3.2 Action layer

- `ProductsAction` binds `q`, `categoryId`, `page` and `size`, creates a `ProductQuery`, and maps JPA entities
  to `ProductSummary` DTOs.
- `StatsAction` obtains aggregate category statistics from `ProductService`.
- DTO projection prevents the JSON plugin from traversing JPA associations or lazy-loaded entity state.

### 3.3 Service layer

- `ProductService.search(...)` uses Jakarta Persistence Criteria queries, a separate count query and a
  category join.
- `ProductQuery` provides bounds checks and a sort-property whitelist.
- `ProductService.statsByCategory()` performs a grouped category query and includes empty categories.
- Each service operation runs in its own Jakarta Persistence 3.2 transaction.

### 3.4 Data layer

Core tables:

| Table | Role |
|---|---|
| `catalog_categories` | Category identity and descriptions |
| `catalog_products` | Product data, category reference and optimistic-lock version |
| `catalog_product_images` | Binary image data separated from product listing data |

The persistence unit is named `catalog`. H2 is the default and is recreated in memory for development and tests.
PostgreSQL is selected with `catalog.db=postgres` or `CATALOG_DB=postgres`.

## 4. Request Flow

```text
GET /api/products
  -> Struts requestTiming interceptor
  -> HTTP GET check
  -> parameter binding
  -> execute()
  -> ProductService.search()
  -> Criteria count + result queries
  -> ProductSummary projection
  -> JSON root serialization
  -> 200 JSON response
```

The action is stateless; no server-side session is required by the API. Database transactions are short-lived
and begin and end inside `ProductService`.

## 5. Security and Validation

- The API endpoints are read-only and do not require authentication in the current demo.
- Bindable parameters are explicitly annotated with `@StrutsParameter`.
- Category identifiers are converted as `Long` values.
- Free-text input is escaped for SQL LIKE wildcards and searched case-insensitively.
- Sort fields are fixed by `ProductQuery.SORTABLE`; arbitrary property names fall back to `name`.
- Paging values are normalized before use.
- HTTP method misuse returns the configured `bad-request` HTML result, normally with status `405`.
- Application exceptions are mapped to HTML error views for `404`, `409` and `500` cases.
- CSRF tokens and secure mutation interceptors apply to HTML mutation actions, not to these read-only endpoints.

## 6. Response and Error Behavior

| Scenario | HTTP result |
|---|---|
| Successful product search | `200 application/json` |
| Successful category statistics | `200 application/json` |
| Request method is not `GET` | `405`, HTML bad-request view |
| Unknown referenced entity on mutating application paths | `404`, HTML not-found view |
| Optimistic-lock conflict on product update | `409`, HTML stale-data view |
| Unexpected server failure | `500`, HTML error view |

The API does not currently define a machine-readable JSON error envelope. The JSON plugin is configured for
successful responses only.

## 7. Data and Consistency

- Product search returns a detached entity snapshot with categories fetched.
- `stockValue` is `price * quantity`.
- Category aggregates include only persisted products and categories.
- Product updates use JPA `@Version` optimistic locking.
- SKU values are normalized to uppercase and stored as `AAA-9999` format.
- A new H2 instance starts with seed data. PostgreSQL retains schema and data.

## 8. Configuration

Key settings:

| Setting | Default |
|---|---|
| Port | `8081` |
| Database profile | `h2` |
| PostgreSQL URL | `jdbc:postgresql://localhost:5432/testdb` |
| PostgreSQL user | `testuser` |
| Multipart/request limit | 5 MB |
| Slow-action threshold | 500 ms |

PostgreSQL credentials come from `CATALOG_DB_PASSWORD`, `CATALOG_DB_URL` and `CATALOG_DB_USER`; passwords are
not stored in the repository.

## 9. Deployment and Runtime

The application is packaged as `struts7-product-catalog.war`. It requires:

- Java 21 or newer
- Jakarta Servlet 6.1 / JSP 4.0
- A Jakarta EE 11-compatible servlet container, such as Jetty 12 ee11
- H2 or PostgreSQL

The embedded Jetty profile is suitable for development and tests. Production deployment should provide a
managed database, connection pool and container-level TLS/ingress.

## 10. Observability

- `RequestTimingInterceptor` adds `X-Response-Time` to successful responses.
- Actions exceeding 500 ms are logged at WARN; faster actions are logged at DEBUG.
- Log4j 2 collects framework, Jetty and Hibernate logs.
- The API has no dedicated metrics, tracing, structured audit logging or access-log schema in the current demo.

## 11. Architecture Constraints and Evolution

Current constraints:

- The API is an extension of a monolithic server-rendered application.
- Services are manually instantiated by `AppContext`.
- No API version prefix or OpenAPI document is currently present.
- Caching is response freshness control rather than application/CDN caching.
- The API is read-only; mutations remain in HTML actions.

Recommended production evolution:

- Add an explicit API version such as `/api/v1`.
- Define a JSON error schema and consistent `4xx`/`5xx` responses.
- Add OpenAPI generation and contract tests.
- Add authentication and authorization for protected catalog operations.
- Add connection pooling, rate limits, metrics and distributed tracing.
- Move mutation operations to explicit REST endpoints if the API becomes the primary integration interface.

## 12. Verification

Automated coverage includes:

- Unit tests for product search, paging and category statistics
- Struts JUnit tests for JSON rendering and parameter binding
- HTTP integration tests for `/api/products` and `/api/stats`
- H2 and optional PostgreSQL configuration tests
