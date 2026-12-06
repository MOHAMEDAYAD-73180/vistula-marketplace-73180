# Vistula Marketplace – Mohamed's Tech Store

Practical Assignment – **Cross-Application REST API Integration** (Team Project – IT, Vistula University)

| | |
|---|---|
| **Student** | Mohamed Ayad – ID **73180** |
| **Partner** | Assil Sediri – ID **73476** |
| **My deployed application** | https://vistula-marketplace-73180.onrender.com |
| **Partner's deployed application** | https://marketlink-empire-files.amusedacorn32.chatgpt.site |
| **Partner's GitHub repository** | https://github.com/Assil-sediri-73476/marketlink-73476 |

---

## 1. Description

A small online marketplace that sells **its own products** and also shows **products from an external supplier** (my partner's application).

- **Our products**: full CRUD (create, read, update, delete, search) stored in **my own database**.
- **External supplier products**: read from my partner's **REST API** by my **backend** and shown in a separate section of the page.
- The two sections are clearly separated: blue = *Source: our database*, orange = *Source: partner REST API*.
- The integration works in both directions: my app reads the partner's `/api/products`, and the partner's app reads mine.
- **If the partner API is down**, my app keeps working. Our products and CRUD work as normal. The external section shows *"temporarily unavailable"* and, if available, the last list it received (marked as cached).

**Technology:** Java 17+, Spring Boot 3.5 (Web, Data JPA), Spring `RestClient`, H2 (local) / PostgreSQL on Supabase (production), HTML + CSS + JavaScript, Docker, Render.

---

## 2. Architecture

```mermaid
flowchart LR
    U1([User's browser]) -->|HTTPS| A
    U2([User's browser]) -->|HTTPS| B

    subgraph A_SYS["Application A — Mohamed 73180 (Render)"]
        A["Spring Boot app<br/>web page + REST API<br/>/api/products<br/>/api/external-products"]
        ADB[("PostgreSQL<br/>Supabase<br/>table: products")]
        A -->|JPA / SQL| ADB
    end

    subgraph B_SYS["Application B — Assil 73476 (Sites)"]
        B["MarketLink — Assil 73476<br/>TypeScript, Cloudflare Workers<br/>/api/products"]
        BDB[("Cloudflare D1<br/>(SQLite)")]
        B -->|SQL| BDB
    end

    A -- "GET /api/products (JSON)" --> B
    B -- "GET /api/products (JSON)" --> A
```

- Each application has **its own database**. Neither app ever connects to the other's database.
- Communication between the apps is **only REST + JSON** (see [API_CONTRACT.md](API_CONTRACT.md)).
- The browser only talks to its own backend. The **backend** calls the partner API (server-to-server).

### Code structure

```
src/main/java/pl/vistula/marketplace/
├── MarketplaceApplication.java        start of the app
├── product/
│   ├── Product.java                   JPA entity (table "products")
│   ├── ProductRepository.java         Spring Data repository (database access)
│   └── ProductController.java         REST CRUD  /api/products
├── external/
│   ├── PartnerApiClient.java          calls the partner API (timeouts, error handling, cache)
│   ├── ExternalProduct.java           partner product (JSON → Java)
│   ├── ExternalProductsResponse.java  what /api/external-products returns
│   └── ExternalProductController.java GET /api/external-products
├── info/InfoController.java           GET /api/info
└── config/DataSeeder.java             demo products on first start
src/main/resources/
├── application.properties             settings (overridable by environment variables)
└── static/ index.html, app.js, style.css   web interface
```

---

## 3. REST API documentation

Base URL: `https://vistula-marketplace-73180.onrender.com` (locally `http://localhost:8080`)

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/products` | List all our products as `{"products": [...]}` (`?name=` filter optional) | 200 | |
| GET | `/api/products/{id}` | One product | 200 | 404 |
| POST | `/api/products` | Create a product | 201 | 400 |
| PUT | `/api/products/{id}` | Update a product | 200 | 400, 404 |
| DELETE | `/api/products/{id}` | Delete a product | 204 | 404 |
| GET | `/api/external-products` | Partner's products, fetched by our backend | 200 (always) | |
| GET | `/api/info` | App info + status | 200 | |

### GET /api/products
```bash
curl https://vistula-marketplace-73180.onrender.com/api/products
```
```json
{
  "products": [
    { "id": "1", "name": "Wireless Mouse", "description": "Ergonomic 2.4 GHz mouse, 1600 DPI", "price": 59.99, "currency": "PLN", "stock": 25, "category": "Accessories", "updatedAt": "2026-12-06T15:00:00Z" },
    { "id": "2", "name": "Mechanical Keyboard", "description": "TKL keyboard with brown switches", "price": 249.00, "currency": "PLN", "stock": 12, "category": "Accessories", "updatedAt": "2026-12-06T15:00:00Z" }
  ]
}
```
This is the shared format agreed with the partner (see [API_CONTRACT.md](API_CONTRACT.md)).

### GET /api/products/{id}
```bash
curl https://vistula-marketplace-73180.onrender.com/api/products/1
```
```json
{ "id": "1", "name": "Wireless Mouse", "description": "Ergonomic 2.4 GHz mouse, 1600 DPI", "price": 59.99, "currency": "PLN", "stock": 25, "category": "Accessories", "updatedAt": "2026-12-06T15:00:00Z" }
```
Not found → `404`.

### POST /api/products
```bash
curl -X POST https://vistula-marketplace-73180.onrender.com/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop Stand","description":"Aluminium, adjustable","price":89.99,"category":"Accessories","stock":15}'
```
`201 Created` (header `Location: /api/products/6`):
```json
{ "id": "6", "name": "Laptop Stand", "description": "Aluminium, adjustable", "price": 89.99, "currency": "PLN", "stock": 15, "category": "Accessories", "updatedAt": "2026-12-06T15:05:00Z" }
```
Invalid data → `400 Bad Request`:
```json
{ "error": "name is required" }
```

### PUT /api/products/{id}
```bash
curl -X PUT https://vistula-marketplace-73180.onrender.com/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Wireless Mouse Pro","description":"3200 DPI","price":79.99,"category":"Accessories","stock":20}'
```
```json
{ "id": "1", "name": "Wireless Mouse Pro", "description": "3200 DPI", "price": 79.99, "currency": "PLN", "stock": 20, "category": "Accessories", "updatedAt": "2026-12-06T15:10:00Z" }
```

### DELETE /api/products/{id}
```bash
curl -X DELETE https://vistula-marketplace-73180.onrender.com/api/products/6
```
`204 No Content` (or `404` if the id does not exist).

### GET /api/external-products
Our backend calls `PARTNER_API_URL + /api/products` and returns:

Partner available:
```json
{
  "source": "Assil's Shop",
  "available": true,
  "fromCache": false,
  "fetchedAt": "2026-12-06T12:00:00Z",
  "message": "Live data from Assil's Shop.",
  "products": [
    { "id": "173c12ae-3695-4e6e-89bf-5575f9be8c16", "name": "Studio Wireless Headphones", "description": "Comfortable over-ear headphones...", "price": 79.9, "currency": "EUR", "stock": 18, "category": "Audio", "updatedAt": "2026-12-06T14:27:04.601Z" }
  ]
}
```
Partner down (we had data before):
```json
{
  "source": "Assil's Shop",
  "available": false,
  "fromCache": true,
  "fetchedAt": "2026-12-06T12:00:00Z",
  "message": "Assil's Shop is temporarily unavailable. Showing the last data we received.",
  "products": [ ... ]
}
```
Partner down (no data yet):
```json
{ "source": "Assil's Shop", "available": false, "fromCache": false, "fetchedAt": null,
  "message": "Assil's Shop is temporarily unavailable. Please try again later.", "products": [] }
```

### GET /api/info
```json
{ "application": "Mohamed's Tech Store", "studentId": "73180", "partner": "Assil's Shop",
  "partnerApi": "https://marketlink-empire-files.amusedacorn32.chatgpt.site", "status": "UP" }
```

More examples are in [`api-tests.http`](api-tests.http).

### How the "partner unavailable" handling works
`PartnerApiClient` uses a **connect timeout (5 s)** and a **read timeout (10 s)**. Any problem (connection refused, timeout, HTTP 4xx/5xx, invalid JSON) is caught. The endpoint still answers `200` with `available: false`, so the page never breaks. The last successful partner response is kept in memory and shown with a "cached" note.

---

## 4. Configuration (environment variables)

| Variable | Example | Default |
|---|---|---|
| `PARTNER_API_URL` | `https://marketlink-empire-files.amusedacorn32.chatgpt.site` | *(empty = not configured)* |
| `PARTNER_NAME` | `Assil's Shop` | `Partner Supplier` |
| `PARTNER_PRODUCTS_PATH` | `/api/products` | `/api/products` |
| `DATABASE_URL` | `jdbc:postgresql://aws-0-eu-central-1.pooler.supabase.com:5432/postgres?sslmode=require` | local H2 file |
| `DATABASE_USERNAME` | `postgres.abcdefghijk` | `sa` |
| `DATABASE_PASSWORD` | *(secret)* | *(empty)* |
| `PORT` | set by Render | `8080` |

---

## 5. Running locally

Requirements: **JDK 17 or 21** and Maven (NetBeans/IntelliJ include Maven).

```bash
git clone https://github.com/mohamedayad-73180/vistula-marketplace-73180.git
cd vistula-marketplace-73180
mvn spring-boot:run
```
Open http://localhost:8080. Without `DATABASE_URL` the app uses a local H2 database in `./data/`.

To also show partner products locally (Windows PowerShell):
```powershell
$env:PARTNER_API_URL="https://marketlink-empire-files.amusedacorn32.chatgpt.site"; $env:PARTNER_NAME="Assil's Shop"; mvn spring-boot:run
```
In **NetBeans**: open the folder as a Maven project → right-click the project → **Run**.

With Docker:
```bash
docker build -t marketplace .
docker run -p 8080:8080 -e PARTNER_API_URL=https://marketlink-empire-files.amusedacorn32.chatgpt.site marketplace
```

Run tests: `mvn test`

---

## 6. Deployment

- **App:** Render (free web service, built from the `Dockerfile`)
- **Database:** Supabase PostgreSQL (free)
- Step-by-step guide: [DEPLOY.md](DEPLOY.md)

> Render's free tier sleeps after 15 minutes without traffic. The first request after that can take up to about a minute while the app wakes up.

---

## 7. Screenshots

| | |
|---|---|
| Both sections – local and partner data | ![Both](docs/screenshots/01-both-sections.png) |
| Adding / editing a product (CRUD) | ![CRUD](docs/screenshots/02-crud.png) |
| Partner API unavailable – local part still works | ![Down](docs/screenshots/03-partner-down.png) |
| My REST API JSON (`/api/products`) | ![API](docs/screenshots/04-api-json.png) |
| Partner's app showing **my** products | ![Partner](docs/screenshots/05-partner-shows-mine.png) |
