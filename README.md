# 🏦 Banking System – Microservices Architecture

A backend banking application built using **Java, Spring Boot, and Microservices Architecture**. This project demonstrates how independent services communicate to provide banking functionalities such as user authentication, account management, fund transfers, payment processing, and fraud detection.

I developed this project to gain practical experience in backend development, REST API design, microservices communication, event-driven architecture, and containerization.

## 🚀 Key Features

- **Authentication & Authorization:** User registration and login with Spring Security and JWT-based authentication.
- **Account Management:** Create and manage bank accounts and retrieve account information.
- **Transaction Management:** Handle fund transfers and maintain transaction records.
- **Payment Integration:** Create payment orders and manage payment status using Razorpay.
- **Fraud Detection:** Analyze transaction events and identify potentially suspicious transactions.
- **Notification Service:** Handle notification-related operations.
- **API Gateway:** Provide a single entry point for client requests and route them to the appropriate services.
- **Rate Limiting:** Control incoming API requests using Spring Cloud Gateway and Redis.
- **Event-Driven Communication:** Use Apache Kafka for asynchronous communication between microservices.

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 17, Java 21 |
| Backend Framework | Spring Boot |
| Security | Spring Security, JWT |
| API Development | REST APIs |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Messaging | Apache Kafka |
| Caching / Rate Limiting | Redis |
| API Gateway | Spring Cloud Gateway |
| Containerization | Docker, Docker Compose |
| Build Tool | Maven |
| Payment Integration | Razorpay |

## 🏗️ Microservices Architecture

The application is divided into seven independent microservices:

| Service | Responsibility | Port |
|---|---|---:|
| API Gateway | Routes client requests | 8080 |
| Account Service | Account management | 8081 |
| Transaction Service | Banking transactions | 8082 |
| Payment Service | Payment processing | 8083 |
| Fraud Detection Service | Transaction fraud checks | 8084 |
| Notification Service | Notifications | 8085 |
| Authentication Service | Registration, login and JWT | 8086 |

### Project Structure

```text
banking-system/
│
├── api-gateway/
├── authentication-service/
├── account-service/
├── transaction-service/
├── payment-service/
├── fraud-detection-service/
├── notification-service/
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

Each microservice has its own responsibilities, configuration, and Dockerfile. The API Gateway acts as the entry point, while Kafka enables event-driven communication between services.

## 🗄️ Database Design

The application uses MySQL with separate databases for individual services.

| Microservice | Database |
|---|---|
| Account Service | `account_db` |
| Authentication Service | `authentication_db` |
| Payment Service | `payment_db` |
| Transaction Service | `transaction_db` |

Redis is used for supporting caching and rate-limiting functionality.

## 🐳 Docker Infrastructure

Docker Compose is used to run the local infrastructure:

- MySQL 8.0
- Redis 7
- Apache Kafka
- Zookeeper

Each microservice also contains its own Dockerfile for building an independent application image.

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java 17 and Java 21
- Maven
- Docker Desktop
- Git
- MySQL-compatible JDBC configuration

### 1. Clone the Repository

```bash
git clone https://github.com/prasadjadhav7843-cyber/banking-system.git

cd banking-system
```

### 2. Configure Environment Variables

Create a `.env` file in the project root using `.env.example` as a reference.

Add the required environment variables, such as:

```env
MYSQL_ROOT_PASSWORD=your_local_password
JWT_SECRET=your_random_jwt_secret
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_gmail_app_password
```

Configure the remaining variables according to your service configurations.

**Important:** Never commit your `.env` file or expose passwords, API keys, JWT secrets, or payment credentials.

### 3. Start Infrastructure Services

```bash
docker compose up -d
```

Check container status:

```bash
docker compose ps
```

This starts MySQL, Redis, Kafka, and Zookeeper.

### 4. Build the Microservices

Build each service using Maven:

```bash
cd account-service
mvn clean package -DskipTests
```

Repeat for the other microservices.

### 5. Run the Microservices

Start each Spring Boot application using IntelliJ IDEA or:

```bash
mvn spring-boot:run
```

Make sure the required environment variables and local service configurations are available.

The API Gateway is accessible at:

```text
http://localhost:8080
```

**Note:** The current Docker Compose configuration starts the infrastructure services. The Spring Boot microservices are run separately during local development.

## 📚 What I Learned

Through this project, I gained practical experience in:

- Developing RESTful APIs using Spring Boot.
- Implementing authentication and authorization with Spring Security and JWT.
- Designing and organizing a microservices-based backend.
- Integrating MySQL using Spring Data JPA and Hibernate.
- Implementing event-driven communication using Apache Kafka.
- Working with Redis and API rate limiting.
- Configuring Spring Cloud Gateway.
- Integrating payment functionality using Razorpay.
- Containerizing applications using Docker.
- Managing application configuration through environment variables.

## 🔮 Future Improvements

- Complete Docker Compose orchestration for all microservices.
- Improve centralized logging and monitoring.
- Add automated unit and integration tests.
- Improve transaction reliability and failure handling.
- Deploy the application to AWS.
- Add CI/CD automation.

## 👨‍💻 Author

**Prasad Jadhav**

MCA Student | Aspiring Java Backend Developer

- GitHub: [prasadjadhav7843-cyber](https://github.com/prasadjadhav7843-cyber)
- LinkedIn: [Prasad Jadhav](https://www.linkedin.com/in/prasad-jadhav-252068297/)

---

⭐ If you find this project interesting, feel free to explore the repository and share your feedback.

*This is an ongoing learning project that I continue to improve as I explore Java backend development and distributed systems.*