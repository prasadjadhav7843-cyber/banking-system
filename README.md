# Banking System

A banking backend project built using Java, Spring Boot, and Microservices Architecture.

I built this project to improve my backend development skills and understand how different services communicate with each other. It includes user authentication, bank account management, transactions, payments, and event-driven communication.

## What this project does

- **User Authentication:** Register and log in using JWT-based authentication.
- **Account Management:** Create bank accounts and manage account details.
- **Transactions:** Process banking transactions between accounts.
- **Payments:** Create payment orders and manage payment status.
- **Fraud Detection:** Process transaction events for fraud checks.
- **Notifications:** Handle notification-related functionality.
- **API Gateway:** Route requests to the appropriate microservices.
- **Rate Limiting:** Limit incoming requests through the gateway.
- **Event Communication:** Use Kafka to exchange events between services.

## Technologies I used

- Java
- Spring Boot
- Spring Security and JWT
- Spring Data JPA and Hibernate
- MySQL
- Apache Kafka
- Redis
- Spring Cloud Gateway
- Docker and Docker Compose
- Maven

## Project structure

```text
banking-system/
├── api-gateway/
├── authentication-service/
├── account-service/
├── transaction-service/
├── payment-service/
├── fraud-detection-service/
├── notification-service/
├── docker-compose.yml
└── README.md
```

Each service handles a separate part of the application. The API Gateway acts as the entry point for client requests, while Kafka is used for asynchronous communication between services.

## Database

I use MySQL with separate databases for these services:

| Service | Database |
|---|---|
| Account Service | `account_db` |
| Authentication Service | `authentication_db` |
| Payment Service | `payment_db` |
| Transaction Service | `transaction_db` |

Redis is also included in the infrastructure for caching-related functionality.

## How to run the project

### 1. Clone the repository

```bash
git clone https://github.com/prasadjadhav7843-cyber/banking-system.git
cd banking-system
```

### 2. Configure environment variables

Create a `.env` file in the project root and add the environment variables required by the application.

For example:

```dotenv
MYSQL_ROOT_PASSWORD=your_local_password
```

Use the variable names expected by your `docker-compose.yml` and service configurations. Never upload passwords, JWT secrets, or payment credentials to GitHub.

### 3. Start the infrastructure

```bash
docker compose up -d
```

This starts the infrastructure configured in Docker Compose, including MySQL, Redis, Kafka, and Zookeeper.

Check the running containers:

```bash
docker compose ps
```

### 4. Run the services

Open a separate terminal for each microservice and run:

```bash
cd authentication-service
mvn spring-boot:run
```

Repeat for the other services, making sure their database and environment configurations are correct.

The API Gateway is configured to run at:

`http://localhost:8080`

## What I learned

While working on this project, I got practical experience with:

- Building REST APIs using Spring Boot.
- Implementing JWT authentication and protecting API endpoints.
- Connecting microservices to MySQL.
- Using Kafka for event-driven communication.
- Configuring Redis and Spring Cloud Gateway.
- Running infrastructure services using Docker Compose.
- Organizing backend code into controllers, services, repositories, and DTOs.

## Author

**Prasad Jadhav**

MCA Student | Aspiring Java Backend Developer

- GitHub: [prasadjadhav7843-cyber](https://github.com/prasadjadhav7843-cyber)

---

This is an ongoing learning project, and I plan to improve it as I learn more about backend development and distributed systems.
