---
description: Repository Information Overview
alwaysApply: true
---

# Courier-Hub Information

## Summary
Courier-Hub is a full-stack JavaFX desktop application for parcel delivery management. Built with MySQL database, Maven build system, and integrated with Safaricom M-Pesa Daraja API for mobile payments. Follows MVC architecture with service layer, data access objects, and business logic separation.

## Structure
Root: src/ contains the Maven project
- src/main/java/com/courierhub/: Core application package
  - Main.java: JavaFX application entry point
  - controllers/: LoginController, RegisterController, CreateParcelController
  - services/: UserService, ParcelService, PaymentService with M-Pesa integration
  - dao/: UserDAO, ParcelDAO, PaymentDAO for CRUD operations
  - models/: User, Parcel, Payment entity classes
  - utils/: DatabaseConnection (JDBC management), SessionManager
- src/main/java/resources/:
  - db/schema.sql: MySQL schema with users, parcels, payments tables
  - views/: FXML files for JavaFX UI
- pom.xml: Maven configuration and dependencies

## Language & Runtime
Language: Java 21+
Build System: Apache Maven
UI Framework: JavaFX 21.0.2
Database: MySQL 8.0.33
Package Manager: Maven

## Dependencies
Main Dependencies:
- JavaFX Controls and FXML (21.0.2)
- MySQL Connector JDBC (8.0.33)
- Gson (2.10.1) for JSON processing
- OkHttp3 (4.11.0) for HTTP requests to M-Pesa API
- jBCrypt (0.4) for password hashing
- Java JWT (4.4.0) for token management
- SLF4J (2.0.9) for logging

## Build & Installation
cd src
mvn clean install
mvn javafx:run
mvn package

## Database
Schema: users (authentication), parcels (shipments), payments (M-Pesa integration)
Connection: JDBC to MySQL at localhost:3306/courier_hub
Initialization: Run src/main/java/resources/db/schema.sql

## Services
- UserService: Authentication (BCrypt), registration, profile management
- ParcelService: Shipment creation, cost calculation, status tracking
- PaymentService: M-Pesa STK Push, callbacks, receipt management

## Entry Point
Main: src/main/java/com/courierhub/Main.java
Configuration: DatabaseConnection.java, PaymentService.java (Daraja API credentials)

