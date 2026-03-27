# Banking API — Spring Boot Microservice

A production-style banking backend demonstrating core fintech concepts.

## Features
- **Idempotency**: prevents duplicate payments using Redis SET NX
- **Redis caching**: account balances cached with 10-second TTL
- **RESTful APIs**: transfer, balance enquiry, health check
- **PostgreSQL**: accounts and payments tables with Flyway migrations

## Tech Stack
Java 17 · Spring Boot 3.2 · PostgreSQL · Redis · Maven

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/health | Health check |
| GET | /api/accounts/{id}/balance | Get balance (Redis cached) |
| POST | /api/payments/transfer | Transfer funds with idempotency |

## How to Run
1. Start PostgreSQL (port 5432, DB: banking_db)
2. Start Redis: `redis-server`
3. Run: `mvn spring-boot:run`
4. Test at: http://localhost:8080/api/health