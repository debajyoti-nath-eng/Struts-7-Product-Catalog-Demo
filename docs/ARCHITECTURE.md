# Product Catalog - Solution Architecture

> **System type:** Monolithic, server-rendered Jakarta EE web application with read-only JSON extensions  
> **Primary stack:** Java 21, Apache Struts 7.5.1, Jakarta Persistence 3.2 / Hibernate 7, JSP, Bootstrap 5.3

## 1. Architectural Goals

| Goal | Architectural decision |
|---|---|
| Fast learning and demonstration | Small monolith with explicit XML and Convention-plugin routing examples |
| Clear separation of concerns | JSP/views, Struts actions, services, JPA entities and database |
| Consistent catalog state | One Jakarta Persistence `EntityManagerFactory` shared by UI and JSON API |
| Safe state changes | CSRF tokens, HTTP method checks, validation, conversion and optimistic locking |
| Portable persistence | H2 by default; PostgreSQL through configuration only |
| Internationalized experience | Server-side resource bundles for English, French and German |

## 2. Context View

```mermaid
flowchart LR
    ADMIN[Catalog administrator] -->|Create, edit, delete| APP
    USER[Dashboard / browser user] -->|Search and view| APP
    CLIENT[JSON API consumer] -->|GET /api/*| APP

    subgraph APP["Struts 7 Product Catalog"]
        UI[Server-rendered JSP and JSON]
        DOMAIN[Catalog services]
        DB[(H2 or PostgreSQL)]
        UI --> DOMAIN --> DB
    end
```

## 3. Container and Component View

```mermaid
flowchart TB
    Browser["Browser / API client"]

    subgraph Runtime["Jakarta EE 11 Servlet Container"]
        Filter["StrutsPrepareAndExecuteFilter"]
        Interceptors["Interceptor stacks<br/>timing, i18n, parameters,<br/>CSRF, HTTP method, upload"]

        subgraph Web["Web layer"]
            XML["XML actions<br/>products"]
            Convention["Convention actions<br/>categories, dashboard, api"]
            JSP["JSP / Struts tags"]
        end

        subgraph Application["Application layer"]
            ProductService["ProductService"]
            CategoryService["CategoryService"]
            AppContext["AppContext"]
        end

        subgraph Persistence["Persistence layer"]
            JPA["Jakarta Persistence 3.2"]
            Hibernate["Hibernate ORM 7"]
            Entities["Category / Product / ProductImage"]
        end
    end

    Browser --> Filter --> Interceptors
    Interceptors --> XML
    Interceptors --> Convention
    XML --> JSP
    Convention --> JSP
    XML --> AppContext
    Convention --> AppContext
    AppContext --> ProductService
    AppContext --> CategoryService
    ProductService --> JPA
    CategoryService --> JPA
    JPA --> Hibernate --> Entities

    Entities --> H2[(H2 in memory)]
    Entities --> Postgres[(PostgreSQL)]
```

## 4. Request Processing

```mermaid
sequenceDiagram
    actor User
    participant Filter as Struts filter
    participant Stack as Catalog interceptors
    participant Action as Struts action
    participant Service as Catalog service
    participant JPA as Jakarta Persistence
    participant DB as Database

    User->>Filter: HTTP request
    Filter->>Stack: timing, i18n, binding, validation
    Stack->>Action: execute / input / save
    Action->>Service: validated use case
    Service->>JPA: transaction and Criteria/JPQL query
    JPA->>DB: SQL
    DB-->>JPA: records
    JPA-->>Service: entities / values
    Service-->>Action: result or domain exception
    Action-->>User: JSP, redirect or JSON
```

Mutation requests use `catalogSecureStack`, which adds HTTP method enforcement and CSRF token validation before
the framework parameter, conversion and validation stages. Read requests use `catalogStack`.

## 5. Routing Strategy

| Area | Configuration | Namespace |
|---|---|---|
| Product list, detail, edit/save, delete, image | `struts.xml` | `/products` |
| Root redirect | `struts.xml` | `/` |
| Categories | Convention plugin and annotations | `/` |
| Dashboard | Convention plugin | `/` |
| JSON product search | Convention plugin | `/api` |
| JSON inventory statistics | Convention plugin | `/api` |

`struts.xml` owns shared interceptor stacks, exception mappings and product screen routing. Convention plugin
classes under `com.example.catalog.actions` own category, dashboard and API routes.

## 6. Domain Model

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : contains
    PRODUCT o|--o| PRODUCT_IMAGE : "may have"

    CATEGORY {
        bigint id PK
        varchar name UK "maximum 60"
        varchar description "maximum 255"
    }

    PRODUCT {
        bigint id PK
        bigint version "optimistic lock"
        varchar sku UK "AAA-9999"
        varchar name "maximum 120"
        varchar description "maximum 2000"
        bigint category_id FK
        decimal price "10 digits, 2 scale"
        integer quantity
        date release_date
        boolean active
        varchar image_content_type
        timestamp created_at
        timestamp updated_at
    }

    PRODUCT_IMAGE {
        bigint product_id PK_FK
        varchar content_type
        varchar file_name
        blob data
    }
```

Image bytes are isolated in `catalog_product_images` so normal product queries do not load large binary data.
The product table stores only the image content type as an availability indicator.

## 7. Persistence and Transaction Model

```mermaid
flowchart LR
    Request["Action use case"] --> Service["ProductService / CategoryService"]
    Service --> Transaction["Jakarta Persistence 3.2 transaction"]
    Transaction --> EM["EntityManager"]
    EM --> Criteria["Criteria API / JPQL"]
    Criteria --> DB["H2 or PostgreSQL"]
    DB --> Detached["Detached result"]
    Detached --> View["JSP / JSON projection"]
```

- Every service operation opens and closes a short-lived transaction through
  `EntityManagerFactory.callInTransaction` or `runInTransaction`.
- H2 uses in-memory `jdbc:h2:mem:catalog` and drops/recreates the schema on startup.
- PostgreSQL uses `update` schema mode, preserving existing data and never dropping tables.
- Service methods return category-fetched or otherwise detached data, avoiding lazy-loading outside a transaction.
- Product updates use JPA `@Version`; stale edit submissions return HTTP 409 through the stale-data view.

## 8. API Runtime View

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Struts JSON action
    participant P as ProductService
    participant DB as Database

    C->>S: GET /api/products?q=&categoryId=&page=&size=
    S->>P: search(ProductQuery)
    P->>DB: count query
    P->>DB: page Criteria query
    DB-->>P: count and products
    P-->>S: Page<Product>
    S-->>C: 200 JSON product summaries

    C->>S: GET /api/stats
    S->>P: statsByCategory()
    P->>DB: category left join and grouped totals
    DB-->>P: CategoryStat[]
    S-->>C: 200 JSON category statistics
```

JSON responses use explicit response objects or DTO projections rather than exposing JPA entities and
associations.

## 9. Security Architecture

| Concern | Current implementation |
|---|---|
| Parameter binding | `@StrutsParameter` on bindable setters and a depth limit |
| OGNL access | Allowlist for catalog model/service packages and Java Locale |
| Method misuse | `@HttpGet` and `@HttpPost` annotations |
| CSRF | Struts token interceptor for mutation forms |
| Upload safety | Content type, extension and 1 MB per-file limits |
| Request size | 5 MB total multipart request limit |
| Conversion | Custom SKU, decimal and ISO date converters |
| Validation | XML, annotation and programmatic validation |
| Stale updates | JPA `@Version` optimistic locking |
| Authentication | Not implemented; the demo is intended for local/trusted use |

## 10. Deployment View

```mermaid
flowchart LR
    subgraph Dev["Development"]
        Maven["Maven"]
        Jetty["Embedded Jetty 12 ee11"]
        H2["In-memory H2"]
        Maven --> Jetty --> H2
    end

    subgraph Verify["Verification"]
        Surefire["Surefire unit tests"]
        Failsafe["Failsafe HTTP tests"]
        TestServer["Jetty test instance :18081"]
        Surefire --> TestServer
        Failsafe --> TestServer
    end

    subgraph Deploy["WAR deployment"]
        WAR["struts7-product-catalog.war"]
        Container["Jakarta EE 11 servlet container"]
        Postgres["PostgreSQL"]
        WAR --> Container --> Postgres
    end
```

The default Maven run uses Jetty port `8081`. `mvn verify` starts a separate test instance on port `18081`,
runs HTTP integration tests, and produces `target/struts7-product-catalog.war`.

## 11. Reliability and Operational Behavior

- Request timing is recorded by `RequestTimingInterceptor`.
- Successful responses expose `X-Response-Time`.
- Actions slower than 500 ms are logged at WARN.
- Log4j 2 collects application and framework logging.
- 404, 409 and 500 failures map to dedicated JSP error views.
- H2 state is ephemeral; PostgreSQL state is persistent.
- The demo has no authentication, clustering, distributed cache or external message broker.

## 12. Evolution Recommendations

1. **Dependency injection:** replace `AppContext` with Spring or CDI integration.
2. **Managed data source:** add HikariCP or container-provided pooling.
3. **API contract:** add `/api/v1`, OpenAPI and consistent JSON error responses.
4. **Security:** introduce authentication, authorization and tenant-aware access.
5. **Operations:** add health checks, metrics, tracing and structured audit logs.
6. **Scale:** introduce caching and externalized configuration for multi-instance deployment.

