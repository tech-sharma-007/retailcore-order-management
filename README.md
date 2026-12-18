# RetailCore - Order Management Platform

## 1. Project Overview

RetailCore is a backend Order Management Platform
developed using Java 21 and Spring Boot 4.

The application follows a Modular Monolith architecture.

It provides three core business modules:

1. Order Management
2. Inventory Management
3. Fulfilment Management

The application supports the complete order lifecycle,
including inventory reservation, order processing,
shipping, delivery and cancellation.

## 2. Technology Stack

Java 21
Spring Boot 4.0.0
Spring Data JPA
Hibernate ORM
H2 Database
Maven
Lombok
Java Records
JUnit 5
Mockito
REST APIs
Git and GitHub
Postman

## 3. Architecture

Architecture Type: Modular Monolith

Application Port: 8080

Modules:

Order Module
- Create orders
- Retrieve orders
- Cancel orders
- Validate order requests
- Manage order statuses

Inventory Module
- Create inventory
- Check stock availability
- Reserve inventory
- Release inventory
- Adjust stock safely
- Prevent overselling

Fulfilment Module
- Create fulfilment records
- Ship orders
- Deliver orders
- Cancel fulfilment
- Validate status transitions

All modules run inside one Spring Boot application.

## 4. Database

Database: H2

Persistence: File-based

Database URL:

jdbc:h2:file:./data/retailcore

H2 Console:

http://localhost:8080/h2-console

Username: sa

Password: blank

The database persists across application restarts.

## 5. Prerequisites

Java JDK 21
Apache Maven
Visual Studio Code or another Java IDE
Postman

Docker and Kafka are not required.

## 6. Build Instructions

Open the project directory.

Execute:

mvn clean test

Start the application:

mvn spring-boot:run

Application URL:

http://localhost:8080

## 7. REST API Endpoints

Order APIs:

POST /api/orders
GET /api/orders
GET /api/orders/{id}
POST /api/orders/{id}/cancel

Inventory APIs:

POST /api/inventory
GET /api/inventory
GET /api/inventory/{sku}
PUT /api/inventory/{sku}/adjust?quantity=5

Fulfilment APIs:

GET /api/fulfilments
POST /api/fulfilments/{orderId}/ship
POST /api/fulfilments/{orderId}/deliver

## 8. Sample API Requests

Create Inventory:

POST /api/inventory

{
  "sku": "LAPTOP001",
  "available": 10
}

Create Order:

POST /api/orders

{
  "sku": "LAPTOP001",
  "quantity": 2
}

Adjust Inventory:

PUT /api/inventory/LAPTOP001/adjust?quantity=5

Ship Order:

POST /api/fulfilments/1/ship

Deliver Order:

POST /api/fulfilments/1/deliver

Cancel Order:

POST /api/orders/1/cancel

## 9. Order Lifecycle

Successful Order:

PENDING
   |
CONFIRMED
   |
PROCESSING
   |
SHIPPED
   |
DELIVERED

Insufficient Inventory:

PENDING
   |
REJECTED

Cancellation:

PROCESSING
   |
CANCELLED

## 10. Validation and Error Handling

The application supports:

Request validation
Global exception handling
HTTP 400 for invalid requests
HTTP 404 for missing resources
HTTP 409 for business rule conflicts

## 11. Concurrency and Transactions

The application uses:

Spring @Transactional
JPA pessimistic locking
JPA optimistic versioning
Inventory reservation tracking
Duplicate cancellation protection

Concurrency tests cover inventory reservation
and simultaneous order cancellation.

## 12. Testing

Testing frameworks:

JUnit 5
Mockito
Spring Boot Test

Implemented tests cover:

Successful order creation
Insufficient inventory
Order cancellation
Duplicate cancellation
Invalid status transitions
Inventory concurrency
Inventory release idempotency
Concurrent cancellation
Order lifecycle
Cancellation lifecycle

Run all tests:

mvn clean test

Test reports:

target/surefire-reports/

## 13. Design Decisions

Modular Monolith:

Selected to provide clean module separation
without requiring distributed infrastructure.

H2 Database:

Selected for lightweight development
and persistent local storage.

Synchronous Communication:

Modules communicate through Spring services
inside the same application.

Database Locking:

Used to reduce inventory overselling
and concurrent cancellation risks.

## 14. Known Limitations

The application currently uses one database.

It is not deployed as independent microservices.

There is no authentication or authorization layer.

The application does not include payment processing.

The application requires further production hardening,
including load testing and security controls.

## 15. Future Improvements

Authentication and authorization
API documentation using OpenAPI
Additional integration testing
Production database migration
Monitoring and observability
CI/CD pipeline
Deployment automation

## 16. AI Assistance

AI assistance was used during development
for architecture planning, code generation,
debugging, test design and documentation.

See AI_WORKING_JOURNAL.md for details.