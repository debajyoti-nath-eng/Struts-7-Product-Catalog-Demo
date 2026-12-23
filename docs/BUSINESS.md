# Product Catalog - Business Architecture

## 1. Executive Summary

The Product Catalog application is a compact catalog and inventory management system for maintaining products,
categories and stock information. It combines operational CRUD workflows with a dashboard and read-only JSON
interfaces for reporting and integration.

**Business outcome:** provide one consistent source for product discovery, category organization and inventory
valuation while keeping the implementation small enough for demonstration and learning.

```mermaid
mindmap
  root((Product Catalog))
    Discover
      Search by name or SKU
      Filter by category
      Navigate result pages
      View product details
    Manage
      Maintain categories
      Create and edit products
      Upload product images
      Remove inactive records
    Report
      Product counts
      Stock quantities
      Stock value
      Low-stock items
    Integrate
      JSON product search
      JSON category statistics
      Dashboard consumption
```

## 2. Business Personas

| Persona | Primary goal | Key actions |
|---|---|---|
| Catalog administrator | Keep catalog information accurate | Add/edit/delete products and categories |
| Inventory reviewer | Understand stock position | Review totals, low stock and category value |
| Storefront/operator | Find products quickly | Search, filter and inspect catalog entries |
| Reporting client | Aggregate inventory data | Consume `/api/stats` and `/api/products` |

## 3. Business Capabilities

```mermaid
flowchart LR
    Admin["Catalog administrator"]

    Admin --> C1["Manage categories"]
    Admin --> C2["Maintain products"]
    Admin --> C3["Maintain product images"]
    Admin --> C4["Review dashboard"]

    C1 --> V1["Unique category name"]
    C1 --> V2["Delete only when unused"]
    C2 --> V3["Unique SKU"]
    C2 --> V4["Valid price and quantity"]
    C2 --> V5["Optimistic update protection"]
    C3 --> V6["Allowed image type"]
    C4 --> V7["Live search and statistics"]
```

## 4. End-to-End Business Workflows

### 4.1 Create or update a product

```mermaid
flowchart TD
    Start(["Open product form"]) --> Load["Load categories and existing data"]
    Load --> Enter["Enter product details"]
    Enter --> Validate{"Valid SKU, name,<br/>price and quantity?"}
    Validate -->|No| Correct["Show field and form errors"]
    Correct --> Enter
    Validate -->|Yes| Conflict{"Stale edit?"}
    Conflict -->|Yes| Stale["Return 409 stale-data view"]
    Conflict -->|No| Upload{"Image supplied?"}
    Upload -->|Yes| Check["Check type, extension and size"]
    Check --> Save["Persist product and image"]
    Upload -->|No| Save
    Save --> View["Redirect to product details"]
```

### 4.2 Delete a category

```mermaid
sequenceDiagram
    actor Admin
    participant UI as Categories screen
    participant Service as CategoryService
    participant DB as Database

    Admin->>UI: Submit delete
    UI->>Service: delete(categoryId)
    Service->>DB: Count products in category
    alt Products exist
        DB-->>Service: product count > 0
        Service-->>UI: CategoryInUseException
        UI-->>Admin: Explain that category is in use
    else No products
        DB-->>Service: product count = 0
        Service->>DB: Delete category
        UI-->>Admin: Success flash message
    end
```

### 4.3 Search and report

```mermaid
flowchart LR
    Request["Search request"] --> Text["Optional name/SKU text"]
    Request --> Category["Optional category"]
    Request --> Page["Page and page size"]
    Text --> Criteria["Normalize and match criteria"]
    Category --> Criteria
    Page --> Bounds["Clamp page and size"]
    Bounds --> Criteria
    Criteria --> Result["Paged product summaries"]
    Result --> Dashboard["Dashboard / API consumer"]
```

## 5. Domain Rules

### 5.1 Product

| Rule | Business behavior |
|---|---|
| Category assignment | Every product belongs to exactly one category |
| SKU uniqueness | Two products cannot share the same SKU |
| SKU format | Three uppercase letters, dash, four digits, for example `ELE-1001` |
| Name | Required, 1-120 characters |
| Description | Optional, maximum 2,000 characters |
| Price | Decimal with two scale digits and a maximum of 10 digits |
| Quantity | Non-negative whole number |
| Status | Active/inactive flag |
| Release date | Optional ISO date |
| Image | One optional image, separately stored |
| Concurrent update | Stale edits are rejected using the version field |

### 5.2 Category

- Name is required and cannot exceed 60 characters.
- Name is unique on a case-insensitive basis.
- Description is optional and cannot exceed 255 characters.
- A category cannot be deleted while any product references it.

### 5.3 Search and pagination

- Text is trimmed and compared case-insensitively with product name and SKU.
- Literal `%` and `_` characters are escaped so they do not become SQL wildcards.
- Category filtering narrows the result to one category.
- Page numbers below 1 become 1.
- Page size is clamped to 1-100.
- A page beyond the final result set is adjusted to the final available page.

### 5.4 Inventory metrics

```mermaid
flowchart LR
    P["Product"] --> PC["Product count"]
    P --> Q["Quantity"]
    P --> PV["Price"]
    Q --> U["Units in stock"]
    PV --> SV["Price x Quantity"]
    Q --> SV
    PC --> C["Category totals"]
    U --> C
    SV --> C
```

| Metric | Calculation |
|---|---|
| Product count | Number of product records in scope |
| Units | Sum of product quantities |
| Stock value | Sum of `price × quantity` |
| Low stock | Quantity below 10 units |
| Category statistic | Product count, units and stock value for a category |

Category statistics include empty categories with zero product count, units and stock value.

## 6. API Consumer Contract

```mermaid
sequenceDiagram
    actor Consumer
    participant API as Catalog API
    participant Catalog as Product catalog

    Consumer->>API: GET /api/products?q=&categoryId=&page=&size=
    API->>Catalog: Search persisted products
    Catalog-->>API: Page and summaries
    API-->>Consumer: 200 JSON

    Consumer->>API: GET /api/stats
    API->>Catalog: Aggregate by category
    Catalog-->>API: Category statistics
    API-->>Consumer: 200 JSON
```

The API is read-only. Product, category and image mutations remain in the server-rendered application.

## 7. Key Business Metrics

| Metric | Purpose | Current source |
|---|---|---|
| Product count | Catalog size | `ProductService.count()` |
| Low-stock count | Operational attention list | Products below quantity 10 |
| Total stock value | Inventory valuation | Sum of price × quantity |
| Category product count | Category population | Category aggregate |
| Category units | Category stock depth | Sum of quantities |
| Category stock value | Category inventory value | Sum of price × quantity |

## 8. Availability and Service Expectations

The demo is intended for local development or trusted internal use. It does not define an SLA.

For production adoption:

- Search and report operations should return HTTP 200 JSON for successful reads.
- Read operations must not change catalog state.
- Page size and result sets must remain bounded.
- Database failures should return a server error.
- H2 availability is process-bound; PostgreSQL availability must be monitored separately.

## 9. Security and Authorization

The current demo does not require authentication for catalog browsing or read-only JSON endpoints.
Mutation actions use CSRF protection and HTTP method restrictions.

```mermaid
flowchart LR
    Request["State change request"] --> Method["HTTP method check"]
    Method --> Token["CSRF token check"]
    Token --> Convert["Type conversion"]
    Convert --> Validate["Validation"]
    Validate --> Lock["Optimistic version check"]
    Lock --> Persist["Persist change"]
```

For production use, define roles and policies for:

- catalog administration;
- inventory reporting;
- public storefront reads;
- private category or stock-value information.

## 10. Data, Privacy and Retention

- The API does not expose image bytes or personal customer data.
- It exposes product identity, SKU, name, category, price, quantity and active status.
- H2 catalog data is recreated or discarded when the process ends.
- PostgreSQL catalog data remains until records or schema are explicitly changed or removed.
- Uploaded images remain in the database and can be delivered inline through the image endpoint.

## 11. Risks and Controls

| Risk | Business impact | Control |
|---|---|---|
| Duplicate SKU | Confusion, incorrect fulfillment | Unique constraint and validation |
| Duplicate category name | Broken reporting or browsing | Case-insensitive uniqueness check |
| Deleting category in use | Loss of product grouping | Block deletion and report product count |
| Stale concurrent edit | Overwrite of newer changes | JPA optimistic locking |
| Invalid quantity or price | Incorrect stock reporting | XML/programmatic and type validation |
| Oversized search page | Slow response or memory pressure | 1-100 page-size clamp |
| Wildcard search abuse | Broad unintended matches | Escape `%` and `_` |
| Unauthorized change | Catalog corruption | CSRF and HTTP method enforcement |

## 12. Scope and Future Opportunities

### In scope

- Product CRUD and detail view
- Category CRUD behavior
- Product image upload/removal
- Search, category filtering and paging
- Dashboard totals and low-stock indication
- Read-only JSON search and category statistics
- English, French and German interfaces

### Future opportunities

- User accounts and role-based authorization
- Versioned REST mutations
- Supplier, warehouse and purchase-order concepts
- Inventory reservations and stock movement history
- OpenAPI and machine-readable JSON errors
- Bulk import/export
- Audit trail and approval workflow
- Notifications for low stock
- Multi-store or tenant isolation

