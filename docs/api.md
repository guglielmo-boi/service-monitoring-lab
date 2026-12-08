# HTTP API contracts

All responses use JSON; errors use Spring Boot's default error representation. All calls are read-only; prices and fees are integer euro cents.

| Service | Request | Success | Errors |
|---|---|---|---|
| Catalog | `GET /products/{id}` | 200, product | 404 unknown product |
| Shipping | `GET /shipping-quotes?zone=local&scenario=normal` | 200, fee | 400 invalid input, 503 simulated failure |
| Checkout | `GET /checkout-quotes?productId=p1&quantity=2&zone=local&scenario=normal` | 200, aggregated quote | 400 invalid input, 404 unknown product, 502 failed dependency |

Defaults: checkout product `p1`, quantity `1`; both shipping and checkout zone `local`, scenario `normal`. Quantity range is 1–100; zones `local`, `remote`; scenarios `normal`, `slow` (800 ms shipping delay), `failure` (503 from shipping). The scenario is intentionally part of the teaching API and must not be exposed in a real deployment.

Examples:

```json
{"id":"p1","name":"Notebook","priceCents":500}
```

```json
{"zone":"local","feeCents":300}
```

```json
{"productId":"p1","quantity":2,"subtotalCents":1000,"shippingCents":300,"totalCents":1300,"currency":"EUR"}
```
