# API Documentation

Base URL: `http://localhost:8080`

Interactive docs: `/swagger-ui.html`  
OpenAPI JSON: `/api-docs`

## Authentication

### Register

`POST /api/auth/register`

```json
{
  "email": "user@example.com",
  "password": "SecurePass123!",
  "fullName": "Jane Doe",
  "phone": "+15551234567",
  "role": "CUSTOMER"
}
```

### Login

`POST /api/auth/login`

```json
{
  "email": "customer@foodorder.local",
  "password": "ChangeMe123!"
}
```

Response includes `accessToken` — use as `Authorization: Bearer <token>`.

## Restaurants

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/restaurants` | No | List active restaurants |
| GET | `/api/restaurants/{id}` | No | Get restaurant |
| GET | `/api/restaurants/mine` | Owner | My restaurants |
| POST | `/api/restaurants` | Owner/Admin | Create |
| PUT | `/api/restaurants/{id}` | Owner/Admin | Update |

## Menu

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/menu/restaurants/{id}` | No | List items |
| POST | `/api/menu/restaurants/{id}/items` | Owner | Add item |
| PUT | `/api/menu/restaurants/{id}/items/{itemId}` | Owner | Update |
| DELETE | `/api/menu/restaurants/{id}/items/{itemId}` | Owner | Delete |

## Orders

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/orders` | Customer | Create order |
| GET | `/api/orders/{id}` | Customer/Owner/Admin | Get order |
| GET | `/api/orders/history` | Customer | Order history |
| POST | `/api/orders/{id}/cancel` | Customer/Owner/Admin | Cancel |
| PUT | `/api/orders/{id}/status` | Owner/Admin | Update status |
| GET | `/api/orders/restaurant/{id}` | Owner/Admin | Restaurant orders |

### Create Order Example

```json
{
  "restaurantId": 1,
  "deliveryAddress": "456 Oak Ave",
  "notes": "No onions",
  "items": [
    { "menuItemId": 1, "quantity": 2 }
  ]
}
```

## Payments

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/payments/orders/{orderId}` | Customer | Mock payment |
| GET | `/api/payments/orders/{orderId}` | Customer/Admin | Payment status |

## Reports

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/reports/orders?startDate=2025-01-01&endDate=2025-12-31` | Owner/Admin | Order report |
| GET | `/api/reports/revenue?startDate=2025-01-01&endDate=2025-12-31` | Admin | Revenue report |

## Users (Admin)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/users/me` | Current profile |
| GET | `/api/users?role=CUSTOMER` | List by role |
| GET | `/api/users/{id}` | Get user |
| POST | `/api/users` | Create user |
| PUT | `/api/users/{id}` | Update user |

## WebSocket

- Endpoint: `/ws/orders` (SockJS)
- Subscribe: `/topic/orders/{orderId}` or `/topic/orders`

Message payload (`OrderStatusNotification`):

```json
{
  "orderId": 1,
  "status": "CONFIRMED",
  "message": "Order status updated to CONFIRMED",
  "timestamp": "2025-05-29T12:00:00Z"
}
```

## Error Format

```json
{
  "timestamp": "2025-05-29T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/orders"
}
```
