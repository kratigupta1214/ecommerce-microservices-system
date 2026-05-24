# E-Commerce Microservices System

A production-style, enterprise-grade e-commerce platform built with **Java 17**, **Spring Boot 3.2.5**, and **Spring Cloud 2023.0.x**. This portfolio project demonstrates microservices architecture patterns including service discovery, API gateway, JWT security, Redis caching, and event-driven communication with Kafka.

> **Ports:** Gateway **8095** (not 8080), Eureka **8761**, services **8101–8104** — see [MASTER_PORTS.md](../MASTER_PORTS.md).

---

## Table of Contents

- [Architecture](#architecture)
- [Microservices Overview](#microservices-overview)
- [Technology Stack](#technology-stack)
- [Kafka Event Flow](#kafka-event-flow)
- [Redis Caching](#redis-caching)
- [Prerequisites](#prerequisites)
- [Quick Start (Docker)](#quick-start-docker)
- [Local Development](#local-development)
- [API Documentation](#api-documentation)
- [Postman Collection](#postman-collection)
- [Deployment & Scalability](#deployment--scalability)
- [Project Structure](#project-structure)

---

## Architecture

```mermaid
flowchart TB
    Client[Client / Postman] --> GW[API Gateway :8080]
    GW --> US[User Service :8081]
    GW --> PS[Product Service :8082]
    GW --> OS[Order Service :8083]
    GW --> IS[Inventory Service :8084]

    GW -.-> Eureka[Discovery Server :8761]
    US -.-> Eureka
    PS -.-> Eureka
    OS -.-> Eureka
    IS -.-> Eureka

    US --> MU[(MySQL user_db)]
    PS --> MP[(MySQL product_db)]
    PS --> Redis[(Redis)]
    OS --> MO[(MySQL order_db)]
    IS --> MI[(MySQL inventory_db)]

    OS -->|ORDER_CREATED| Kafka[Kafka]
    Kafka -->|consume| IS
```

### Request Flow

1. Clients send requests to the **API Gateway** (single entry point).
2. Gateway validates **JWT** for protected routes and forwards `X-User-Name` headers.
3. Gateway uses **Eureka** (`lb://service-name`) for dynamic routing.
4. Each microservice owns its **database** (database-per-service pattern).

---

## Microservices Overview

| Service | Port | Responsibility |
|---------|------|----------------|
| **discovery-server** | 8761 | Netflix Eureka service registry |
| **api-gateway** | 8080 | Spring Cloud Gateway, JWT filter, routing |
| **user-service** | 8081 | Registration, login, JWT issuance, user CRUD |
| **product-service** | 8082 | Product catalog CRUD with Redis cache |
| **order-service** | 8083 | Order creation, Kafka event publishing |
| **inventory-service** | 8084 | Stock management, Kafka event consumption |

### Design Patterns Used

- **API Gateway** – Centralized routing, authentication, and cross-cutting concerns
- **Service Discovery** – Dynamic registration and load-balanced routing
- **Database per Service** – Independent MySQL instances per bounded context
- **Event-Driven Architecture** – Async inventory updates via Kafka
- **Cache-Aside** – Redis caching for frequently read products
- **DTOs & Validation** – Jakarta Bean Validation on all request payloads
- **Global Exception Handling** – Consistent error responses across services

---

## Technology Stack

| Layer | Technologies |
|-------|-------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5, Spring Cloud 2023.0.1 |
| Discovery | Netflix Eureka |
| Gateway | Spring Cloud Gateway |
| Security | JWT (jjwt 0.12.x), Spring Security |
| Databases | MySQL 8.0 (4 instances) |
| Cache | Redis 7 |
| Messaging | Apache Kafka + Zookeeper |
| Build | Maven (multi-module) |
| Containers | Docker, Docker Compose |

---

## Kafka Event Flow

When a customer places an order:

```
Order Service                    Kafka                    Inventory Service
     |                              |                              |
     |-- Save order to DB --------->|                              |
     |-- Publish ORDER_CREATED ---->|                              |
     |                              |-- Consume event ------------>|
     |                              |                              |-- Deduct stock
     |                              |                              |-- Update MySQL
```

### Event Payload (`order-events` topic)

```json
{
  "eventType": "ORDER_CREATED",
  "orderId": 1,
  "orderNumber": "ORD-A1B2C3D4",
  "username": "john",
  "totalAmount": 389.97,
  "items": [
    {
      "productId": 1,
      "productName": "Wireless Headphones",
      "quantity": 2,
      "unitPrice": 149.99
    }
  ],
  "timestamp": "2026-05-19T10:30:00"
}
```

The inventory service validates available stock and decrements quantities atomically. If stock is insufficient, an `InsufficientStockException` is raised (Kafka will retry based on consumer configuration).

---

## Redis Caching

Product Service caches individual products by ID:

| Operation | Cache Behavior |
|-----------|----------------|
| `GET /api/products/{id}` | `@Cacheable` – reads from Redis (30 min TTL) |
| `POST /api/products` | `@CacheEvict(allEntries)` – clears cache |
| `PUT /api/products/{id}` | `@CachePut` + `@CacheEvict` – updates cache |
| `DELETE /api/products/{id}` | `@CacheEvict` by key – removes entry |

Cache key pattern: `products::<productId>`

---

## Prerequisites

- **JDK 17+**
- **Maven 3.9+**
- **Docker & Docker Compose** (recommended)
- **Postman** (optional, for API testing)

---

## Quick Start (Docker)

```bash
# Clone and enter project
cd ecommerce-microservices-system

# Copy environment file (optional)
cp .env.example .env

# Build and start all services
docker compose up --build -d

# Wait ~2-3 minutes for all services to register with Eureka
docker compose ps
```

### Verify Services

| Endpoint | URL |
|----------|-----|
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8095 |
| User Service (direct) | http://localhost:8101 |

### Seed Users (password: `password`)

| Username | Email | Role |
|----------|-------|------|
| admin | admin@ecommerce.com | ADMIN |
| john | john@example.com | USER |

### Test Login

```bash
curl -X POST http://localhost:8095/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"password"}'
```

### Stop Services

```bash
docker compose down
docker compose down -v   # also remove volumes
```

---

## Local Development

### 1. Start Infrastructure

```bash
docker compose up -d mysql-user mysql-product mysql-order mysql-inventory redis zookeeper kafka
```

### 2. Start Discovery Server

```bash
mvn -pl discovery-server spring-boot:run
```

### 3. Start Microservices (separate terminals)

```bash
mvn -pl user-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

### Build All Modules

```bash
mvn clean package -DskipTests
```

---

## API Documentation

All external traffic goes through the **API Gateway** at `http://localhost:8095`.

### Authentication (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/auth/register` | Register new user |
| POST | `/api/users/auth/login` | Login, returns JWT |

### Users (Protected)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | List all users |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users/username/{username}` | Get user by username |

### Products (Protected)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List products (`?category=Electronics`) |
| GET | `/api/products/{id}` | Get product (cached) |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Soft-delete product |

### Orders (Protected)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order (triggers Kafka) |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/number/{orderNumber}` | Get by order number |
| GET | `/api/orders/user/{username}` | User order history |

### Inventory (Protected)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/inventory` | List all inventory |
| GET | `/api/inventory/product/{productId}` | Stock for product |
| POST | `/api/inventory` | Create inventory record |
| PATCH | `/api/inventory/product/{productId}/quantity?quantity=100` | Update stock |

### Authorization Header

```
Authorization: Bearer <jwt_token>
```

---

## Postman Collection

Import `postman/Ecommerce-Microservices.postman_collection.json` into Postman.

1. Run **Auth > Login (john)** – saves JWT to `jwt_token` variable
2. Run protected endpoints – Bearer auth is applied automatically

---

## Deployment & Scalability

### Horizontal Scaling

Each stateless microservice can be scaled independently:

```bash
docker compose up -d --scale product-service=3 --scale order-service=2
```

Eureka + Gateway load balancing (`lb://product-service`) distributes traffic across instances.

### Production Recommendations

| Area | Recommendation |
|------|----------------|
| **Secrets** | Use Vault/AWS Secrets Manager for JWT secret & DB passwords |
| **Kafka** | Managed Kafka (Confluent Cloud, MSK) with multiple brokers |
| **MySQL** | RDS/Cloud SQL with read replicas per service |
| **Redis** | ElastiCache cluster mode for HA caching |
| **Gateway** | Multiple gateway instances behind ALB/nginx |
| **Observability** | Add Spring Cloud Sleuth/Zipkin, Prometheus, Grafana |
| **Resilience** | Circuit breakers (Resilience4j), retry policies for Kafka |
| **CI/CD** | GitHub Actions → build images → push to ECR/GCR → K8s deploy |

### Kubernetes (High Level)

```
Ingress → API Gateway Deployment (HPA)
              ↓
    Eureka / Spring Cloud Kubernetes
              ↓
    [user, product, order, inventory] Deployments + Services
              ↓
    StatefulSets / Managed Services (MySQL, Redis, Kafka)
```

---

## Project Structure

```
ecommerce-microservices-system/
├── pom.xml                          # Parent POM
├── docker-compose.yml
├── .env.example
├── README.md
├── postman/
│   └── Ecommerce-Microservices.postman_collection.json
├── discovery-server/
├── api-gateway/
├── user-service/
├── product-service/
├── order-service/
└── inventory-service/
```

Each service follows a layered structure:

```
src/main/java/com/ecommerce/<service>/
├── controller/
├── service/impl/
├── repository/
├── entity/
├── dto/request|response/
├── exception/
├── config/
└── (kafka|security|mapper)
```

---

## License

This project is intended for portfolio and educational purposes.

---

**Built with Spring Boot & Spring Cloud** | Enterprise Microservices Architecture
