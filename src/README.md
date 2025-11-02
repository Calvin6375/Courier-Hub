# CourierHub

## Overview
CourierHub is a JavaFX-based parcel delivery management system that streamlines registration, shipment tracking, and billing for courier operators.

## Features
- **User authentication**: Secure login and registration flows backed by BCrypt password hashing.
- **Parcel management**: Create shipments, calculate costs from weight and distance, and monitor status transitions.
- **Payment processing**: Integrates with Safaricom M-Pesa Daraja APIs for STK push flows (sandbox ready).
- **Admin dashboard**: Access system-wide shipment visibility for operations teams.

## Tech Stack
- **Runtime**: Java 21, JavaFX 21
- **Build tool**: Maven with `javafx-maven-plugin`
- **Persistence**: MySQL (schema in `src/main/java/resources/db/schema.sql`)
- **Libraries**: SLF4J, OkHttp, Gson, jBCrypt, java-jwt

## Prerequisites
- JDK 21+
- Maven 3.9+
- MySQL server

## Setup
1. Clone the repository and open the project root in your IDE.
2. Update `PaymentService` with your M-Pesa Daraja sandbox credentials.
3. Create a MySQL database using the DDL in `src/main/java/resources/db/schema.sql`.
4. Configure database connection properties in `DatabaseConnection.java`.

## Run the App
1. Install dependencies and launch the JavaFX app:
   ```bash
   mvn -f src/pom.xml clean javafx:run
   ```
2. Log in with an existing account or register a new user to access dashboards.

## Next Steps
- **Production readiness**: Externalize secrets and switch to live Daraja endpoints.
- **Testing**: Add automated unit and integration test coverage for core services.
