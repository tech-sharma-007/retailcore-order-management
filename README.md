# RetailCore - Order Management Platform

## 1. Project Overview

RetailCore is a backend Order Management Platform developed
using Java 21 and Spring Boot 4.0.0.

The application follows a Modular Monolith architecture.

It consists of three core business modules:

1. Order Management
2. Inventory Management
3. Fulfilment Management

The application supports:

- Customer order creation
- Inventory availability checking
- Inventory reservation
- Order confirmation and rejection
- Order cancellation
- Inventory restoration
- Fulfilment channel selection
- Order shipping and delivery
- Request validation
- Global exception handling
- Concurrency protection

The primary objective is to provide a reliable,
maintainable and testable order management backend.

## 2. Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Programming language |
| Spring Boot 4.0.0 | Backend application framework |
| Spring Data JPA | Database persistence |
| Hibernate ORM | JPA implementation |
| H2 Database | File-based database |
| Maven | Build and dependency management |
| Lombok | Boilerplate reduction |
| Java Records | Request DTOs |
| JUnit 5 | Automated testing |
| Mockito | Mocking dependencies |
| Spring Boot Test | Integration testing |
| Postman | REST API testing |
| Git | Version control |
| GitHub | Source code repository |

Docker and Apache Kafka are not required.

## 3. Architecture

Architecture Type: Modular Monolith

Application Port: 8080

The application contains three business modules.

### 3.1 Order Management

Responsibilities:

- Create customer orders
- Retrieve orders
- Validate order requests
- Coordinate inventory reservation
- Manage order statuses
- Handle order cancellation
- Coordinate fulfilment creation

Main components:

- OrderController
- OrderService
- OrderRepository
- CustomerOrder
- CreateOrderRequest

### 3.2 Inventory Management

Responsibilities:

- Create inventory records
- Retrieve inventory
- Check stock availability
- Reserve inventory
- Release reserved inventory
- Adjust available stock
- Prevent duplicate stock restoration
- Reduce inventory overselling risks

Main components:

- InventoryController
- InventoryService
- InventoryRepository
- Inventory
- Reservation
- ReservationRepository

### 3.3 Fulfilment Management

Responsibilities:

- Create fulfilment records
- Store fulfilment channel
- Ship orders
- Deliver orders
- Cancel fulfilment
- Validate fulfilment status transitions

Main components:

- FulfilmentController
- FulfilmentService
- FulfilmentRepository
- Fulfilment
- FulfilmentStatus
- FulfilmentChannel

### 3.4 Module Communication

All modules run within a single Spring Boot application.

Modules communicate synchronously through Spring services.

For example:

OrderController
    |
OrderService
    |
    +-- InventoryService
    |
    +-- FulfilmentService
    |
OrderRepository

A single database is shared across the modules.

This architecture avoids distributed transaction complexity
while maintaining logical separation of business responsibilities.

## 4. Database Design

Database: H2

Persistence Type: File-based

JDBC URL:

jdbc:h2:file:./data/retailcore

Main entities:

### CustomerOrder

Stores:

- Order ID
- SKU
- Quantity
- Order status
- Fulfilment channel

### Inventory

Stores:

- SKU
- Available quantity
- Version

The version field supports optimistic locking.

### Reservation

Stores:

- Order ID
- SKU
- Reserved quantity
- Released status

Reservation records support inventory restoration
and duplicate-release protection.

### Fulfilment

Stores:

- Order ID
- Fulfilment status
- Fulfilment channel

### H2 Console

URL:

http://localhost:8080/h2-console

Username: sa

Password: blank

The JDBC URL is:

jdbc:h2:file:./data/retailcore

The H2 Console is intended for local development only.

The database persists across application restarts.

## 5. Prerequisites

Required:

- Java JDK 21
- Apache Maven
- Visual Studio Code or another Java IDE
- Postman

Not required:

- Docker
- Docker Compose
- Apache Kafka
- External database server

## 6. Build and Run

Open the project directory.

Verify Java:

java -version

Verify Maven:

mvn -version

Run automated tests:

mvn clean test

Build and verify:

mvn clean verify

Start the application:

mvn spring-boot:run

Application URL:

http://localhost:8080

Alternatively, run the packaged application:

java -jar target/retailcore-0.0.1-SNAPSHOT.jar

Ensure another application instance is not already
using port 8080 or the H2 database file.

## 7. REST API Endpoints

### Order APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/orders | Create order |
| GET | /api/orders | Retrieve all orders |
| GET | /api/orders/{id} | Retrieve order by ID |
| POST | /api/orders/{id}/cancel | Cancel order |

### Inventory APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/inventory | Create inventory |
| GET | /api/inventory | Retrieve all inventory |
| GET | /api/inventory/{sku} | Retrieve inventory by SKU |
| PUT | /api/inventory/{sku}/adjust?quantity=5 | Adjust available stock |

### Fulfilment APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/fulfilments | Retrieve fulfilments |
| POST | /api/fulfilments/{orderId}/ship | Ship order |
| POST | /api/fulfilments/{orderId}/deliver | Deliver order |

Total REST endpoints: 11

## 8. Sample API Requests

### 8.1 Create Inventory

POST /api/inventory

Request:

```json
{
  "sku": "LAPTOP001",
  "available": 10
}
```

Expected result:

Inventory record created with 10 available units.

### 8.2 Create Order

POST /api/orders

Request:

```json
{
  "sku": "LAPTOP001",
  "quantity": 2,
  "fulfilmentChannel": "HOME_DELIVERY"
}
```

Example response:

```json
{
  "id": 1,
  "sku": "LAPTOP001",
  "quantity": 2,
  "fulfilmentChannel": "HOME_DELIVERY",
  "status": "PROCESSING"
}
```

The order ID depends on existing database records.

If sufficient inventory is available, the order
is processed and a fulfilment record is created.

### 8.3 Verify Inventory Reservation

GET /api/inventory/LAPTOP001

After reserving 2 units from an initial stock of 10,
the available quantity should be 8.

### 8.4 Adjust Inventory

PUT /api/inventory/LAPTOP001/adjust?quantity=5

Adds 5 units to available inventory.

Negative adjustments reduce available inventory.

Adjustments that would make stock negative are rejected.

### 8.5 Ship Order

POST /api/fulfilments/1/ship

No request body required.

The order and fulfilment statuses change to SHIPPED
when the transition is valid.

### 8.6 Deliver Order

POST /api/fulfilments/1/deliver

No request body required.

The order and fulfilment statuses change to DELIVERED
when the transition is valid.

### 8.7 Cancel Order

POST /api/orders/1/cancel

No request body required.

Eligible orders are cancelled and reserved
inventory is restored.

Orders already shipped or delivered cannot be cancelled.

## 9. Order Lifecycle

### Successful Order

PENDING
    |
CONFIRMED
    |
PROCESSING
    |
SHIPPED
    |
DELIVERED

During successful synchronous order creation,
PENDING and CONFIRMED are intermediate states.

The create-order API normally returns PROCESSING
when inventory reservation succeeds.

### Insufficient Inventory

PENDING
    |
REJECTED

When inventory is insufficient:

- The order becomes REJECTED.
- Available inventory remains unchanged.
- Fulfilment is not created.

### Order Cancellation

PROCESSING
    |
CANCELLED

When an eligible order is cancelled:

- Order status becomes CANCELLED.
- Reserved inventory is restored.
- Fulfilment status becomes CANCELLED.

Duplicate cancellation does not restore stock again.

## 10. Fulfilment Channels

The application supports three fulfilment channels.

### HOME_DELIVERY

Customer orders a product for home delivery.

### CLICK_AND_COLLECT

Customer orders online and selects store collection.

### MARKETPLACE

Order is associated with a third-party marketplace channel.

The selected channel is stored in both
CustomerOrder and Fulfilment records.

HOME_DELIVERY is used as the default channel
when no channel is supplied.

Current implementation supports channel selection
and persistence.

Advanced routing, such as pickup-store assignment,
courier selection and marketplace-provider integration,
is not implemented.

## 11. Validation and Error Handling

The application uses:

- Jakarta Bean Validation
- @Valid
- @NotBlank
- @Min
- @RestControllerAdvice
- @ExceptionHandler

HTTP error handling:

| HTTP Status | Description |
|-------------|-------------|
| 400 | Invalid request |
| 404 | Resource not found |
| 409 | Business rule conflict |

Examples:

- Empty SKU returns HTTP 400.
- Negative order quantity returns HTTP 400.
- Unknown order ID returns HTTP 404.
- Duplicate inventory creation returns HTTP 409.
- Invalid fulfilment transition returns HTTP 409.

Validation errors include field-level messages.

## 12. Transactions and Concurrency

The application uses Spring @Transactional
to maintain consistency across database operations.

### Inventory Reservation

Inventory reservation follows these steps:

1. Check for an existing reservation.
2. Lock the inventory row.
3. Verify available quantity.
4. Deduct the requested quantity.
5. Create a reservation record.

### Pessimistic Locking

InventoryRepository uses:

@Lock(LockModeType.PESSIMISTIC_WRITE)

This helps coordinate concurrent inventory updates.

### Optimistic Versioning

Inventory uses:

@Version

Hibernate manages the version field to detect
conflicting entity updates.

### Cancellation Protection

Order cancellation uses pessimistic locking
to coordinate concurrent cancellation requests.

Reservation release status prevents repeated
stock restoration in sequential duplicate requests.

Concurrency integration tests verify the implemented
behavior under selected simultaneous-request scenarios.

## 13. Automated Testing

Testing frameworks:

- JUnit 5
- Mockito
- Spring Boot Test

The last confirmed test suite contained:

15 tests
0 failures
0 errors
0 skipped tests

Test coverage includes:

- Successful order creation
- Insufficient inventory
- Order cancellation
- Duplicate cancellation
- Invalid order status transitions
- Inventory concurrency
- Inventory release idempotency
- Concurrent cancellation
- Complete order lifecycle
- Cancellation lifecycle
- Fulfilment channel assignment

Supported channels tested:

- HOME_DELIVERY
- CLICK_AND_COLLECT
- MARKETPLACE

Run tests:

mvn clean test

Test reports:

target/surefire-reports/

Passing tests demonstrate the implemented scenarios,
but do not guarantee complete production concurrency safety.

## 14. Design Decisions

### Modular Monolith

Selected to keep business modules logically separated
without introducing distributed infrastructure.

### Synchronous Communication

Modules communicate through Spring service calls.

This simplifies transaction management and debugging.

### H2 Database

Selected for lightweight local development,
persistent storage and easy setup.

### Database Locking

Pessimistic locking was selected for inventory
reservation and cancellation coordination.

### Java Records

Used for request DTOs to reduce boilerplate
and provide immutable data carriers.

### Lombok

Used for constructors, getters and setters
where appropriate.

### No Kafka or Docker

The development environment restricted installation
of Kafka and Docker.

The application was therefore implemented without
external messaging infrastructure.

## 15. Known Limitations

The current implementation:

- Supports one SKU per order.
- Does not support multi-item orders.
- Does not support partial cancellation.
- Uses one shared H2 database.
- Is not deployed as independent microservices.
- Does not include authentication or authorization.
- Does not include payment processing.
- Does not implement advanced fulfilment routing.
- Has not undergone production load testing.
- Requires further security and operational hardening.

These limitations reflect deliberate scope prioritization
for the take-home assessment.

## 16. Future Improvements

Potential enhancements include:

- Multi-item orders
- Atomic multi-item inventory reservation
- Partial cancellation
- Advanced fulfilment routing
- Store pickup location assignment
- Marketplace provider integration
- Authentication and authorization
- OpenAPI documentation
- PostgreSQL database migration
- Flyway or Liquibase database migrations
- Additional concurrency and load testing
- Monitoring and observability
- CI/CD pipeline
- Deployment automation

## 17. AI Assistance

Microsoft Copilot was used during development for:

- Architecture planning
- Project structure generation
- Code generation
- Technical decision support
- Debugging
- Unit test development
- Integration test development
- Documentation

AI-generated suggestions were reviewed,
implemented and validated incrementally.

The developer performed Maven builds,
Postman testing, debugging and Git operations.

For more information, see:

AI_WORKING_JOURNAL.md

## 18. Project Repository

The project is maintained using Git and GitHub.

Latest confirmed commit:

451b85f

Commit message:

Refactor RetailCore code and configure H2 console

The local main branch was confirmed synchronized
with origin/main, with a clean working tree.