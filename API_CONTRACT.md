# Shared API contract (Mohamed 73180 ↔ partner)

Both applications expose **the same endpoint with the same JSON format**, so each one can read the other's products.
Each app can use any technology (Java, Python, Node...) as long as it follows this contract.

## Endpoint every app must expose

```
GET {APP_URL}/api/products
```

- Public (no login, no API key)
- Response: `200 OK`, `Content-Type: application/json`
- Body: **a JSON array** of products

## Product JSON

```json
[
  {
    "id": 1,
    "name": "Wireless Mouse",
    "description": "Ergonomic 2.4 GHz mouse, 1600 DPI",
    "price": 59.99,
    "category": "Accessories",
    "stock": 25
  }
]
```

| Field         | Type              | Required | Notes                          |
|---------------|-------------------|----------|--------------------------------|
| `id`          | number or string  | yes      | unique in the owner's database |
| `name`        | string            | yes      | max 100 characters             |
| `description` | string            | no       | max 500 characters             |
| `price`       | number            | yes      | in PLN, e.g. `59.99`           |
| `category`    | string            | no       |                                |
| `stock`       | integer           | yes      | `0` or more                    |

Extra fields are allowed: the other side ignores them.

## Rules

1. Communication only through this REST API. No access to the other app's database.
2. The consuming app calls the API **from its backend**, with a timeout.
3. If the API doesn't answer, the consuming app keeps working and shows "partner unavailable".
4. Field names are lowercase camelCase, exactly as above.

## Quick test

```bash
curl https://YOUR-APP.onrender.com/api/products
```
