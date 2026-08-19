# Banking Microservices Application

A backend banking application built using Java and Spring Boot with a microservices architecture.

## 🚧 Project Status

This project is currently **under development**.

The **Account Service is completed**, and other microservices and integrations are being developed.

## 🛠️ Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- MySQL
- Apache Kafka
- Redis
- Docker
- Maven
- Lombok

## 📦 Microservices

### 1. Account Service ✅

The Account Service is responsible for managing bank accounts.

Current features:
- Create bank account
- Get account details
- Update account information
- Account validation
- Database integration using MySQL
- REST APIs
- Exception handling
- DTO-based request and response

### 2. Transaction Service 🚧

Currently under development.

Planned features:
- Deposit
- Withdrawal
- Money transfer
- Transaction history
- Kafka event integration

### 3. Notification Service 🚧

Planned for sending notifications after successful transactions.

### 4. API Gateway 🚧

Planned as the single entry point for all microservices.

## 🏗️ Architecture

The project follows a microservices architecture where different banking functionalities are separated into independent services.

```text
                    API Gateway
                         |
          +--------------+--------------+
          |              |              |
    Account Service  Transaction    Notification
          |             Service         Service
          |                |
        MySQL           MySQL
                           |
                         Kafka
                           |
                         Redis
