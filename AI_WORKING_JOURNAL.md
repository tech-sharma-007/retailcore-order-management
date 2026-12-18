# AI Working Journal

Project: RetailCore - Order Management Platform

Assessment: CECI Backend Developer Take-Home Assessment

Development Environment:
Java 21
Spring Boot 4.0.0
Maven
Visual Studio Code
Git
Postman
H2 Database
JUnit 5
Mockito

AI Assistant: Microsoft Copilot

==================================================
1. PROJECT OBJECTIVE
==================================================

Develop a backend Order Management Platform
supporting:

Order creation
Inventory reservation
Order processing
Order cancellation
Shipping
Delivery
Inventory management
Validation and error handling

The objective was to develop a working,
testable and maintainable backend application.

==================================================
2. AI ASSISTANCE USED
==================================================

Microsoft Copilot was used for:

Architecture planning
Project structure generation
Spring Boot configuration
REST API implementation
Database entity design
Repository implementation
Service-layer implementation
Request validation
Exception handling
Concurrency protection
JUnit test generation
Mockito test generation
Integration test development
Troubleshooting
Documentation preparation

==================================================
3. ARCHITECTURE DECISIONS
==================================================

Initial Architecture:

Microservices with Apache Kafka.

Final Architecture:

Modular Monolith.

Reason:

The development environment did not permit
installation of Apache Kafka or Docker.

A Modular Monolith was selected to maintain
clear separation between business modules
while avoiding additional infrastructure.

The final application contains:

Order Module
Inventory Module
Fulfilment Module

All modules run in one Spring Boot application.

==================================================
4. TECHNOLOGY DECISIONS
==================================================

Java 21:
Selected for modern Java language features.

Spring Boot 4:
Selected as the application framework.

Java Records:
Used for request DTOs.

Lombok:
Used to reduce boilerplate code.

Spring Data JPA:
Used for database persistence.

H2 Database:
Selected for lightweight local development.

Maven:
Used for dependency management and builds.

JUnit 5 and Mockito:
Used for automated testing.

==================================================
5. DEVELOPMENT PROCESS
==================================================

Phase 1:
Project structure created.

Phase 2:
Order Management implemented.

Phase 3:
Inventory Management implemented.

Phase 4:
Fulfilment Management implemented.

Phase 5:
Order cancellation implemented.

Phase 6:
Request validation implemented.

Phase 7:
Global exception handling improved.

Phase 8:
Unit tests implemented.

Phase 9:
Inventory concurrency testing implemented.

Phase 10:
Concurrent cancellation protection implemented.

Phase 11:
Inventory adjustment safety implemented.

Phase 12:
Fulfilment lifecycle implemented.

Phase 13:
HTTP 404 error handling implemented.

Phase 14:
Integration tests implemented.

Phase 15:
Documentation prepared.

==================================================
6. PROBLEMS ENCOUNTERED
==================================================

Problem 1:
Java compilation failed.

Error:
release version 21 not supported

Cause:
Maven was using an older Java environment
in the VS Code terminal.

Resolution:
Configured JAVA_HOME to use JDK 21.

Problem 2:
H2 database connection failed.

Error:
Database may be already in use.

Cause:
Another application process was holding
the H2 database file.

Resolution:
Stopped the previous application process
and restarted Spring Boot.

Problem 3:
Inventory concurrency test failed.

Error:
Expected one successful reservation,
but two were reported.

Cause:
Previously used order IDs could already
exist in the persistent test database.

Resolution:
Updated tests to generate unique order IDs.

Problem 4:
API validation errors were generic.

Resolution:
Implemented structured validation responses
using RestControllerAdvice.

==================================================
7. TESTING APPROACH
==================================================

Manual Testing:

Postman was used to verify:

Inventory creation
Order creation
Inventory deduction
Fulfilment creation
Order cancellation
Inventory restoration
Duplicate cancellation
Insufficient inventory
Unknown SKU handling
Request validation
Inventory adjustments
Shipping
Delivery
Invalid status transitions
Missing-resource errors

Automated Testing:

JUnit 5
Mockito
Spring Boot Test

Tests cover:

Successful order creation
Insufficient inventory
Order cancellation
Duplicate cancellation
Invalid cancellation states
Inventory concurrency
Inventory release idempotency
Concurrent cancellation
Order lifecycle
Cancellation lifecycle

Tests were executed using:

mvn clean test

==================================================
8. HUMAN VALIDATION
==================================================

AI-generated code was reviewed and
implemented incrementally.

The developer:

Created and modified project files.
Configured the Java environment.
Executed Maven builds.
Started the Spring Boot application.
Tested REST APIs using Postman.
Reviewed API responses.
Identified and reported failures.
Applied fixes.
Executed automated tests.
Verified business workflows.

AI-generated suggestions were not treated
as automatically correct.

Testing and troubleshooting were used
to validate the implementation.

==================================================
9. KEY LEARNINGS
==================================================

Spring Boot application structure
Modular Monolith architecture
REST API development
Spring Data JPA
Database transactions
Pessimistic locking
Optimistic versioning
Concurrency testing
JUnit 5
Mockito
Integration testing
Exception handling
API validation
Maven troubleshooting
H2 database persistence

==================================================
10. KNOWN LIMITATIONS
==================================================

The application is not deployed
as independent microservices.

Kafka and Docker are not used.

The application uses H2 rather than
a production database.

Authentication and authorization
are not implemented.

Additional load testing and production
hardening would be required.

==================================================
11. FINAL SUMMARY
==================================================

Microsoft Copilot assisted with project
planning, code generation, debugging,
testing and documentation.

The developer implemented and validated
the application incrementally.

The final architecture was selected
based on the assessment scope and
development environment constraints.

The project demonstrates backend
development, transaction management,
REST APIs, database persistence,
concurrency handling and automated testing.