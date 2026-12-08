# Running the delivery services

Fill in the four database groups in `.env` using `.env.example` as a guide. With Docker Desktop running, start the services and their dependencies:

```powershell
docker compose up -d --build order payment courier notification
```

The APIs listen on localhost ports 8000 (Order), 8001 (Payment), 8002 (Courier), and 8003 (Notification). Each service owns its database. Kafka carries the order and payment facts between them.

## Existing payment-first flow

1. `POST http://localhost:8002/couriers` with `{"name":"A courier"}` creates an available courier and returns its ID.
2. `POST http://localhost:8000/orders` with `{"pickupAddress":"Pickup street","deliveryAddress":"Delivery street","items":[{"itemId":1,"quantity":2}]}` creates an order and returns its ID, status, and price. Payment creates a `PENDING` record from `orders.created`.
3. Once `GET http://localhost:8001/payments/orders/{orderId}` shows `PENDING`, `POST http://localhost:8001/payments/orders/{orderId}/pay` marks it `PAID`. This models a completed payment; no external payment gateway is connected. Order consumes `payments.paid`, selects a courier through Courier's API, and publishes `orders.picked_up`.
4. `PATCH http://localhost:8000/orders/{orderId}/deliver` completes a picked-up order. Payment records a courier earning of 20% of the order price, Courier becomes available again, and Notification records the event.

Read the current state through `GET /orders/{orderId}`, `GET /payments/orders/{orderId}`, `GET /payments/couriers/{courierId}/balance`, `GET /payments/couriers/{courierId}/turnover`, `GET /payments/couriers/{courierId}/history`, and `GET /notifications/orders/{orderId}` on the service ports above.

Order pricing currently uses 1 unit per item and a 0.1 delivery fee per item. If payment succeeds but no courier is available, Order becomes `REJECTED` and Payment records `REFUNDED` as its local status. No external refund transaction occurs.
