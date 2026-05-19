## Test bằng Postman, mở lên và thử các endpoint
```endpoint
POST http://localhost/api/products/stock-in Kèm theo header X-User = Nathan
POST http://localhost/api/products/stock-out Kèm theo header X-User = Nathan
GET http://localhost/api/products/inspect
DELETE http://localhost/api/products/{id} Kèm theo header X-Role = ADMIN
```