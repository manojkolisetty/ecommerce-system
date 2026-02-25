# E-Commerce System - Microservices

Two Spring Boot microservices for managing inventory and orders.

## Services

1. **Inventory Service** (Port 8082) - Manages product inventory with batch tracking
2. **Order Service** (Port 8081) - Handles order placement with inventory validation

## Tech Stack

- Java 17
- Spring Boot 3.2.5
- H2 Database
- Spring Data JPA
- Liquibase
- Maven

## Setup & Run

### Prerequisites
- Java 17+
- Maven 3.6+ (or use included `mvnw`)

> **Windows Users**: Use `.\mvnw` instead of `./mvnw`

### Start Inventory Service (Terminal 1)
```bash
cd inventory-service
./mvnw spring-boot:run
```
Runs on http://localhost:8082

### Start Order Service (Terminal 2)
```bash
cd order-service
./mvnw spring-boot:run
```
Runs on http://localhost:8081

## API Endpoints

### Inventory Service

**GET /inventory/{productId}** - Get inventory batches sorted by expiry date
```json
{
  "productId": 1001,
  "productName": "Laptop",
  "batches": [
    {"batchId": 1, "quantity": 50, "expiryDate": "2026-06-25"}
  ]
}
```

**POST /inventory/update** - Deduct inventory
```json
// Request
{"productId": 1002, "quantity": 10}

// Response
{
  "productId": 1002,
  "productName": "Smartphone",
  "quantityDeducted": 10,
  "updatedBatchIds": [9],
  "message": "Inventory updated successfully."
}
```

### Order Service

**POST /order** - Place an order
```json
// Request
{"productId": 1002, "quantity": 3}

// Response
{
  "orderId": 1,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 3,
  "status": "PLACED",
  "reservedFromBatchIds": [9],
  "message": "Order placed. Inventory reserved."
}
```

## H2 Database Console

- **Inventory**: http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:inventorydb`
  - Username: `sa` | Password: `password`

- **Orders**: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:orderdb`
  - Username: `sa` | Password: `password`

## Running Tests

```bash
cd inventory-service
./mvnw test

cd ../order-service
./mvnw test
```

## Project Structure

```
ecommerce-system/
├── inventory-service/
│   ├── src/main/java/.../inventoryservice/
│   │   ├── controller/    # REST endpoints
│   │   ├── service/       # Business logic
│   │   ├── repository/    # Data access
│   │   ├── model/         # JPA entities
│   │   ├── dto/           # Request/Response objects
│   │   ├── factory/       # Factory pattern classes
│   │   └── exception/     # Custom exceptions
│   └── src/main/resources/
│       └── db/changelog/  # Liquibase + CSV data
│
└── order-service/
    ├── src/main/java/.../orderservice/
    │   ├── controller/
    │   ├── service/
    │   ├── repository/
    │   ├── model/
    │   └── dto/
    └── src/main/resources/
        └── db/changelog/
```

## Design Pattern

**Factory Pattern** in Inventory Service allows different inventory handling strategies:
- `DefaultInventoryHandler` - Deducts from earliest expiry first (FEFO)
- `PerishableInventoryHandler` - For future use with perishable items

## Swagger Documentation

- Inventory: http://localhost:8082/swagger-ui.html
- Orders: http://localhost:8081/swagger-ui.html
