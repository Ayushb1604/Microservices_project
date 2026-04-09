# ShopFlow — Microservices E-Commerce Platform

![Java](https://img.shields.io/badge/Java-17-orange?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green?logo=springboot)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0-green)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-3.x-black?logo=apachekafka)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

A production-grade microservices platform demonstrating real-world patterns:
**Saga**, **CQRS**, **Circuit Breaker**, **JWT security**, **event-driven architecture**,
and **distributed tracing** — built on Spring Boot 3 and Spring Cloud.

---

## Architecture

```
Client → API Gateway (8080) → [User, Order, Inventory, Payment Services]
                                         ↕ Kafka (async events)
Infrastructure: Eureka (8761) · Config Server (8888) · Zipkin (9411)
```

## Services

| Service           | Port | Description                        |
|-------------------|------|------------------------------------|
| API Gateway       | 8080 | JWT validation, routing, CORS      |
| Service Registry  | 8761 | Eureka discovery server            |
| Config Server     | 8888 | Centralised config store           |
| User Service      | 8081 | Registration, login, JWT issuance  |
| Order Service     | 8082 | Order placement, Saga orchestration|
| Inventory Service | 8083 | Stock management, Kafka consumer   |
| Payment Service   | 8084 | Payments, Circuit Breaker          |

## Patterns Used

| Pattern | Where |
|---------|-------|
| Saga (Choreography) | Order → Inventory → Payment via Kafka |
| CQRS | Order Service read/write separation |
| Circuit Breaker | Resilience4j on Payment Service |
| API Gateway Pattern | Spring Cloud Gateway + JWT filter |
| Database per Service | Separate PostgreSQL per service |
| Event-Driven | Kafka topics: order.placed, payment.result |
| Service Discovery | Eureka — no hardcoded URLs |
| Centralised Config | Spring Cloud Config Server |
| Distributed Tracing | Micrometer + Zipkin |

## Quick Start

### Prerequisites
- JDK 17+
- Maven 3.9+
- Docker Desktop

### 1. Start Infrastructure
```bash
docker-compose up -d
```

### 2. Start Services (in order)
```bash
# Terminal 1
cd service-registry && mvn spring-boot:run

# Terminal 2
cd config-server && mvn spring-boot:run

# Terminal 3
cd api-gateway && mvn spring-boot:run

# Terminals 4-7
cd user-service && mvn spring-boot:run
cd order-service && mvn spring-boot:run
cd inventory-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run
```

### 3. Verify
- Eureka Dashboard: http://localhost:8761
- Zipkin Tracing: http://localhost:9411
- Swagger (User): http://localhost:8081/swagger-ui.html
- Swagger (Order): http://localhost:8082/swagger-ui.html

### 4. Test the Saga Flow
```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Alice","email":"alice@test.com","password":"password123"}'

# Login — copy the token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@test.com","password":"password123"}'

# Place order
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"shippingAddress":"123 Main St","items":[{"productId":"PRODUCT_UUID","quantity":2}]}'
```

## Tech Stack

- **Java 17** · **Spring Boot 3.2** · **Spring Cloud 2023**
- **Spring Cloud Gateway** · **Eureka** · **Config Server** · **OpenFeign**
- **Apache Kafka** · **Resilience4j** · **Spring Security + JWT (jjwt 0.12)**
- **PostgreSQL** · **Spring Data JPA** · **MapStruct** · **Lombok**
- **SpringDoc OpenAPI (Swagger)** · **Micrometer + Zipkin**
- **Docker Compose** · **Kubernetes manifests**
- **JUnit 5** · **Mockito** · **AssertJ**

## Commit Convention
This project follows [Conventional Commits](https://www.conventionalcommits.org/):
```
feat(order): add saga compensation on payment failure
fix(gateway): handle missing Authorization header gracefully
test(user): add registration edge case coverage
```

## License
MIT
