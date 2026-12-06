# Shared API contract (Mohamed 73180 ↔ Assil 73476)

Both applications expose **the same endpoint with the same JSON format**, so each one can read the other's products.
Mohamed's app is Java / Spring Boot; Assil's app is TypeScript / Cloudflare Workers. The contract is what connects them.

| | Mohamed 73180 | Assil 73476 |
|---|---|---|
| Product API | https://vistula-marketplace-73180.onrender.com/api/products | https://marketlink-empire-files.amusedacorn32.chatgpt.site/api/products |

## Endpoint every app exposes

```
GET {APP_URL}/api/products
```

- Public (no login, no token)
- `200 OK`, `Content-Type: application/json`
- Body: an object with a `products` array (empty array when there are no products)
- Only the app's **own** products (never the partner's), at most 500

## JSON format

```json
{
  "products": [
    {
      "id": "1",
      "name": "Wireless Mouse",
      "description": "Ergonomic 2.4 GHz mouse, 1600 DPI",
      "price": 59.99,
      "currency": "PLN",
      "stock": 25,
      "category": "Accessories",
      "updatedAt": "2026-12-06T15:00:00Z"
    }
  ]
}
```

| Field | Type | Rule |
|---|---|---|
| `id` | string | not empty, unique in the owner's database |
| `name` | string | not empty |
| `description` | string | may be empty `""`, never `null` |
| `price` | number | 0 – 1,000,000, at most 2 decimals |
| `currency` | string | 3 uppercase letters (Mohamed: `PLN`, Assil: `EUR`) |
| `stock` | integer | 0 – 1,000,000 |
| `category` | string | not empty |
| `updatedAt` | string | ISO-8601 time of the last change |

Extra fields are ignored by the other side.

## Rules

1. Communication only through this REST API. No access to the other app's database.
2. The consuming app calls the API **from its backend**, with a timeout.
3. If the API doesn't answer or the JSON is invalid, the consuming app keeps working and shows "partner unavailable".
4. Administrator tokens are never exchanged; the read endpoint is public.
