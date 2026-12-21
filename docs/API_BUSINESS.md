# Product Catalog API - Business Document

## 1. Business Purpose

The Product Catalog API gives web and application clients a reusable, read-only view of the product catalog.
It supports catalog browsing, inventory insight and dashboard reporting without exposing JPA entities or
requiring direct database access.

The API is currently a component of the Product Catalog Demo, not a separate public service. It shares data
with the product list, category management and dashboard screens.

## 2. Business Goals

- Help users find products quickly by text or category.
- Provide predictable paging for catalog lists.
- Show inventory totals and stock value by category.
- Surface low-stock and catalog totals for operational decisions.
- Keep catalog data consistent across UI and API consumers.

## 3. Primary Personas

| Persona | Need |
|---|---|
| Catalog administrator | Search, inspect and maintain product and category data |
| Dashboard user | Review products, stock levels and stock value |
| Storefront integration | Retrieve product summaries for display or downstream processing |
| Reporting client | Aggregate inventory data by category |

## 4. Business Capabilities

### 4.1 Product discovery

Consumers search products using an optional free-text query and category filter. Text matches product names
and SKUs. Search is case-insensitive.

The list is paginated and returns total record and page counts so clients can render navigation consistently.
The API defaults to page 1 and 10 records per page.

### 4.2 Inventory reporting

The statistics endpoint summarizes:

- number of products in a category;
- number of units in stock;
- combined stock value.

Stock value is calculated as `unit price × quantity`. Categories with no products are retained in the
statistics response with zero totals.

### 4.3 Catalog consistency

The API reads the same database used by the application. Product search and dashboard statistics therefore
reflect persisted catalog changes. It does not maintain a separate cache or snapshot.

## 5. Domain Rules

### 5.1 Product

- A product belongs to exactly one category.
- SKU is unique across products.
- SKU format is three uppercase letters, a dash and four digits, for example `ELE-1001`.
- Name is required and limited to 120 characters.
- Description is optional and limited to 2,000 characters.
- Price is a decimal value with up to 10 digits, two decimal places.
- Quantity is a non-negative integer in the application model.
- Active status indicates whether the product is active.
- Product updates use optimistic locking to reject stale edits.
- Images are separate from product records and are not included in product summaries.

### 5.2 Category

- Category name is unique and case-insensitively reserved.
- Name is required and limited to 60 characters.
- Description is optional and limited to 255 characters.
- A category can be deleted only when no product references it.

### 5.3 Search

- Text is trimmed before matching.
- Search text is matched against product name and SKU.
- `categoryId` may narrow the result to one category.
- A page number below 1 becomes 1.
- Page size is limited to 1-100.
- If a requested page is beyond the final page, the API returns the final available page.

### 5.4 Statistics

- `products` is the count of product records in the category.
- `units` is the sum of product quantities.
- `stockValue` is the sum of `price × quantity`.
- Categories with no products are included with zero totals.

## 6. API Contract

### 6.1 Product search

```http
GET /api/products?q=&categoryId=&page=&size=
Accept: application/json
```

Example:

```http
GET /api/products?q=ELE-1001&categoryId=1&page=1&size=10
```

The response identifies the current page, page size, complete result count and page count, and provides a flat
list of product summaries.

### 6.2 Category statistics

```http
GET /api/stats
Accept: application/json
```

The response is an array ordered by category name.

## 7. Consumer Workflows

### 7.1 Dashboard product search

1. The consumer requests `/api/products` with optional search text and category.
2. The application executes the search against the current catalog.
3. The consumer renders the items and pagination metadata.
4. A subsequent page or filter request replaces the result set.

### 7.2 Category reporting

1. The consumer requests `/api/stats`.
2. The application groups products by category.
3. The consumer presents category, product count, stock units and stock value.

### 7.3 Catalog changes through the application

1. An administrator creates or edits a product or category.
2. The application validates and persists the change.
3. A later API read reflects the updated persisted state.

## 8. Key Business Metrics

| Metric | Meaning |
|---|---|
| Product count | Number of catalog product records |
| Low-stock count | Products with quantity below 10 units |
| Units | Sum of quantities for one category or the catalog |
| Stock value | Sum of price × quantity |
| Search result count | Number of products matching text/category criteria |
| Page count | Number of pages for the current search and page size |

The dashboard currently defines low stock as fewer than 10 units.

## 9. Availability and Service Expectations

The API is intended for internal or trusted consumers. It has no defined API SLA in the demo.

Recommended expectations for production:

- successful reads return JSON with HTTP `200`;
- read operations do not alter catalog data;
- search and report results reflect persisted transactions;
- oversized page sizes are bounded;
- database failures are reported as server errors;
- API and database availability are monitored separately.

## 10. Authentication and Authorization

The current demo does not require authentication or authorization for `/api/products` or `/api/stats`.
Catalog mutations are protected by Struts CSRF tokens and HTTP method restrictions in the HTML application.

For production use, read authorization should be decided according to customer, tenant and reporting
requirements. A public storefront may receive a safe catalog-only response, while inventory value and internal
reporting may require restricted access.

## 11. Data Privacy and Retention

The API returns catalog and inventory fields only:

- product identity and SKU;
- product name and category;
- price and quantity;
- active status;
- aggregate category statistics.

It does not return uploaded image bytes or personal customer data. Catalog records are retained while the
database is active. H2 data is in memory and is lost when the process ends; PostgreSQL data is retained until
records or schema are explicitly removed.

## 12. Out of Scope

The current API does not provide:

- product creation, update or deletion;
- category management;
- image upload or retrieval;
- authentication or authorization;
- API versioning;
- bulk operations;
- CSV or XML formats;
- webhook or event delivery;
- offline caching;
- explicit pagination links or a machine-readable JSON error contract.

These operations remain in the application UI or are candidates for a future REST contract.

## 13. Risks and Controls

| Risk | Current control |
|---|---|
| Invalid category identifier | Typed parameter conversion and database lookup for mutations |
| Excessive page size or result sets | Page size clamp from 1 to 100 |
| Text wildcard abuse | `%` and `_` wildcard characters are escaped |
| Invalid sort properties | Sort property whitelist |
| Stale product updates | JPA optimistic-lock version |
| Duplicate SKU or category name | Unique database constraints and application validation |
| Unauthorized mutation | CSRF and HTTP method checks on HTML mutation actions |
| Database credential exposure | Environment variables for PostgreSQL credentials |

## 14. Success Criteria

The API is successful when:

- product searches return current catalog records and correct paging metadata;
- category filters produce only products belonging to the selected category;
- text searches match names and SKUs case-insensitively;
- category statistics include every category and accurate totals;
- a requested page is valid and bounded;
- read operations do not expose image bytes or entity internals;
- dashboard and API consumers use the same underlying persisted catalog state.
