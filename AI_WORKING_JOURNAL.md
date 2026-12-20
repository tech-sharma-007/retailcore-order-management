# AI Working Journal

Project: RetailCore - Order Management Platform

Assessment: CECI Backend Developer Take-Home Assessment

AI Assistant: Microsoft Copilot

Development Stack:
- Java 21
- Spring Boot 4.0.0
- Spring Data JPA
- Hibernate ORM
- H2 Database
- Maven
- Lombok
- Java Records
- JUnit 5
- Mockito
- Spring Boot Test
- Visual Studio Code
- Postman
- Git and GitHub


==================================================
1. PROJECT OBJECTIVE
==================================================

The objective was to develop a backend Order
Management Platform supporting the core order
processing lifecycle.

The application supports:

- Order creation
- Inventory availability checking
- Inventory reservation
- Order confirmation and rejection
- Order cancellation
- Inventory restoration
- Fulfilment channel selection
- Shipping and delivery
- Request validation
- Global exception handling
- Concurrency protection

The primary goal was to build a functional,
maintainable and testable backend application
within the assessment constraints.


==================================================
2. AI ASSISTANCE USED
==================================================

Microsoft Copilot was used to assist with:

- Architecture planning
- Project structure generation
- Spring Boot configuration
- REST API implementation
- JPA entity design
- Repository implementation
- Service-layer implementation
- Transaction management
- Request validation
- Exception handling
- Concurrency protection
- Unit test development
- Integration test development
- Debugging and troubleshooting
- Documentation preparation

AI-generated suggestions were implemented
incrementally and validated through Maven builds,
Postman requests and automated tests.


==================================================
3. ARCHITECTURE DECISION
==================================================

Initial Approach:

Microservices with Apache Kafka.

Final Approach:

Modular Monolith without Kafka or Docker.

Reason:

The development environment restricted
installation of Kafka and Docker.

The modular monolith architecture was selected
to maintain logical separation between business
modules without requiring distributed infrastructure.

The application contains three modules:

1. Order Management
2. Inventory Management
3. Fulfilment Management

All modules run within one Spring Boot application.

Modules communicate synchronously through
Spring service calls.

Benefits:

- Simpler development
- Easier debugging
- Single application deployment
- Shared database transactions
- Reduced infrastructure requirements

Trade-offs:

- Modules cannot be deployed independently.
- All modules share one database.
- Independent service scaling is not supported.
- Distributed messaging is not implemented.

This decision prioritized working functionality
and maintainability over unnecessary complexity.


==================================================
4. AI SUGGESTIONS ACCEPTED
==================================================

4.1 Constructor-Based Dependency Injection

AI suggested using Lombok @RequiredArgsConstructor
with final dependencies.

This approach was accepted because:

- Dependencies are explicit.
- Constructor injection improves testability.
- Boilerplate code is reduced.
- Mockito mocks can be passed directly.

4.2 Java Records for DTOs

Java Records were selected for request DTOs.

Benefits:

- Concise syntax
- Immutable data carriers
- Reduced boilerplate
- Clear request structure

4.3 Centralized Exception Handling

AI suggested using @RestControllerAdvice.

This was implemented to handle:

- Request validation errors
- Invalid arguments
- Missing resources
- Business rule conflicts

HTTP status codes:

400 - Bad Request
404 - Not Found
409 - Conflict

4.4 Database Transactions

@Transactional was used for operations involving
multiple related database changes.

For example:

Order creation
Inventory reservation
Fulfilment creation

This helps ensure database consistency when
unexpected failures occur.

4.5 Database Locking

Pessimistic locking was implemented for
inventory reservation.

Optimistic versioning was retained in the
Inventory entity using @Version.

Order-level locking was also introduced
to coordinate concurrent cancellation requests.


==================================================
5. AI SUGGESTIONS CHALLENGED OR MODIFIED
==================================================

5.1 Kafka and Microservices

Initial AI suggestions included independent
microservices and Apache Kafka.

These were not adopted because the development
environment restricted installation.

The implementation was changed to a
Kafka-free modular monolith.

5.2 Multi-Item Orders

AI suggested implementing multi-item orders
using OrderItem entities.

After reviewing the assessment scope,
this feature was deferred.

Reason:

- The existing implementation supported
  the core single-item order lifecycle.
- Multi-item support required significant
  changes to reservation and cancellation.
- Introducing it late could increase
  regression risk.
- The assessment emphasized prioritization
  and technical decision-making.

The experimental changes were reverted.

The final implementation supports one SKU
per order.

5.3 Inventory Concurrency Test

An AI-generated concurrency test initially
used fixed order IDs.

The test passed during an earlier run but
failed during a later execution.

The failure was investigated.

Existing reservations in the persistent
H2 database could cause the reservation
method to return true for previously used
order IDs.

The test was modified to generate unique
order IDs for each execution.

The updated test passed.

This demonstrated the importance of
reviewing AI-generated test assumptions.

5.4 JPA Entity Constructors

Different Lombok constructor approaches
were reviewed.

@NoArgsConstructor was retained for JPA
entity compatibility.

@AllArgsConstructor was considered where
appropriate.

Explicit constructors were preferred where
business defaults or Hibernate-managed
fields required additional control.


==================================================
6. DEVELOPMENT PROCESS
==================================================

Phase 1:
Project structure and Spring Boot setup.

Phase 2:
Order Management implementation.

Phase 3:
Inventory Management implementation.

Phase 4:
Fulfilment Management implementation.

Phase 5:
Order cancellation and inventory restoration.

Phase 6:
Request validation.

Phase 7:
Global exception handling.

Phase 8:
JUnit and Mockito unit tests.

Phase 9:
Inventory concurrency testing.

Phase 10:
Concurrent cancellation protection.

Phase 11:
Inventory adjustment safety.

Phase 12:
Fulfilment lifecycle implementation.

Phase 13:
HTTP 404 error handling.

Phase 14:
Order lifecycle integration tests.

Phase 15:
Fulfilment channel selection and persistence.

Phase 16:
Fulfilment channel integration tests.

Phase 17:
README and AI Working Journal documentation.

Phase 18:
Code refactoring and H2 Console configuration.

Phase 19:
Git commits and GitHub synchronization.


==================================================
7. TECHNICAL PROBLEMS AND RESOLUTIONS
==================================================

Problem 1: Java Version Mismatch

Error:

release version 21 not supported

Cause:

The VS Code terminal was using an older
Java environment for Maven.

Resolution:

Configured JAVA_HOME to use the installed
Eclipse Adoptium JDK 21.

Verified using:

java -version
javac -version
mvn -version

The Maven build subsequently succeeded.


Problem 2: H2 Database Lock

Error:

Database may be already in use.

Cause:

A previous application process was holding
the file-based H2 database.

Resolution:

Identified the running process using Windows
command-line tools.

Stopped the previous application instance.

Restarted Spring Boot.

The existing database was preserved.


Problem 3: Inventory Concurrency Test Failure

Error:

Expected one successful reservation,
but two were reported.

Cause:

The test reused fixed order IDs against
a persistent database.

Existing reservations could interfere
with subsequent test executions.

Resolution:

Updated the test to use unique order IDs.

Executed the tests again.

The updated concurrency test passed.


Problem 4: Generic Validation Errors

Initial API responses contained generic
HTTP 400 messages.

Resolution:

Implemented custom validation handling
using @RestControllerAdvice and
MethodArgumentNotValidException.

Validation responses now include
field-level error messages.


Problem 5: Concurrent Cancellation Risk

Two simultaneous cancellation requests
could potentially attempt to release
the same reserved inventory.

Resolution:

Added pessimistic locking when retrieving
orders for cancellation.

Added a concurrent cancellation
integration test.

The test verified that inventory was
restored once in the tested scenario.


Problem 6: H2 Console Access

The application connected successfully
to H2, but the browser-based H2 Console
initially returned HTTP 404.

Resolution:

Added the Spring Boot 4 H2 Console dependency
and reviewed the application configuration.

The database remained file-based.


==================================================
8. TESTING AND VALIDATION
==================================================

8.1 Manual API Testing

Postman was used to verify:

- Inventory creation
- Inventory retrieval
- Inventory adjustment
- Order creation
- Order retrieval
- Inventory reservation
- Order cancellation
- Inventory restoration
- Duplicate cancellation
- Insufficient inventory
- Unknown SKU handling
- Request validation
- Shipping
- Delivery
- Invalid status transitions
- Missing-resource errors
- Fulfilment channel assignment

8.2 Automated Testing

Frameworks:

JUnit 5
Mockito
Spring Boot Test

Automated tests covered:

- Successful order creation
- Insufficient inventory
- Order cancellation
- Duplicate cancellation
- Invalid cancellation states
- Inventory concurrency
- Inventory release idempotency
- Concurrent cancellation
- Order lifecycle
- Cancellation lifecycle
- Fulfilment channel assignment

8.3 Test Results

Last confirmed automated test execution:

Tests executed: 15
Failures: 0
Errors: 0
Skipped: 0

Build result:

BUILD SUCCESS

Command:

mvn clean test

These results validate the implemented
test scenarios.

They do not establish complete production
concurrency or load-test coverage.


==================================================
9. HUMAN VALIDATION AND RESPONSIBILITY
==================================================

AI-generated code was not treated as
automatically correct.

The developer performed the following:

- Created and modified project files.
- Configured the Java development environment.
- Executed Maven builds.
- Started and stopped Spring Boot.
- Tested REST APIs using Postman.
- Reviewed API responses.
- Identified unexpected failures.
- Investigated concurrency test behavior.
- Applied code and test changes.
- Executed automated tests.
- Reviewed JPA entity constructors.
- Reviewed repository locking behavior.
- Verified transaction behavior.
- Managed Git commits.
- Synchronized the project with GitHub.

Technical decisions were adjusted based on
environment constraints, implementation scope
and observed test results.


==================================================
10. KEY TECHNICAL LEARNINGS
==================================================

The project provided practical experience with:

- Modular Monolith architecture
- Spring Boot application structure
- REST API development
- Constructor-based dependency injection
- Java Records
- Lombok
- Spring Data JPA
- Hibernate ORM
- Entity lifecycle management
- Database transactions
- Pessimistic locking
- Optimistic versioning
- Inventory reservation
- Idempotency
- Concurrency testing
- JUnit 5
- Mockito
- Integration testing
- Request validation
- Global exception handling
- Maven troubleshooting
- H2 database persistence
- Git and GitHub


==================================================
11. KNOWN LIMITATIONS
==================================================

The current implementation:

- Supports one SKU per order.
- Does not support multi-item orders.
- Does not support partial cancellation.
- Uses one shared H2 database.
- Is not deployed as independent microservices.
- Does not use Kafka or Docker.
- Does not include authentication.
- Does not include authorization.
- Does not implement payment processing.
- Supports fulfilment channel selection
  but not advanced routing.
- Has not undergone production load testing.

Further security, scalability and
operational improvements would be required
before production deployment.


==================================================
12. FUTURE IMPROVEMENTS
==================================================

Potential enhancements:

- Multi-item orders
- Atomic multi-item inventory reservation
- Partial cancellation
- Advanced fulfilment routing
- Store pickup location selection
- Marketplace provider integration
- Authentication and authorization
- OpenAPI documentation
- PostgreSQL database migration
- Flyway or Liquibase schema migrations
- Additional concurrency testing
- Load testing
- Monitoring and observability
- CI/CD automation
- Production deployment configuration


==================================================
13. GIT AND VERSION CONTROL
==================================================

Git was used to track project development.

Confirmed commits:

c2cb1f8
Initial RetailCore order management implementation

2ba533a
Add fulfilment channel selection and
persistence with integration tests

451b85f
Refactor RetailCore code and configure H2 console

The main branch was synchronized with
origin/main.

The working tree was confirmed clean.

GitHub was used to maintain the source code
and development history.


==================================================
14. FINAL REFLECTION
==================================================

Microsoft Copilot supported architecture
planning, implementation, debugging,
testing and documentation.

The developer made the final decisions
about architecture, implementation scope
and acceptance of AI-generated suggestions.

The most important learning was that
AI-generated code and tests require
independent verification.

The inventory concurrency test failure
demonstrated how incorrect test assumptions
can produce misleading results.

The final implementation prioritized
working business functionality,
transaction consistency, maintainability
and automated testing.

The project demonstrates practical backend
engineering skills using Java, Spring Boot,
JPA, REST APIs and database concurrency
control.