# Food Ordering API

Production-style **Food Ordering Application** built for application profiling, architecture analysis, security guardrails, PR review automation, CI/CD pipeline detection, and repository analysis tooling.

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3 |
| Build | Maven |
| Database | MySQL + JPA / Hibernate |
| Authentication | JWT + RBAC (`ADMIN`, `RESTAURANT_OWNER`, `CUSTOMER`) |
| API | REST + OpenAPI (Swagger) |
| Real-time | WebSocket (STOMP) order notifications |
| Infrastructure | Docker, docker-compose |
| CI/CD | GitHub Actions |

## Architecture

Layered architecture with clear package boundaries:

- `controller` — REST endpoints
- `service` — business logic
- `repository` — JPA data access
- `dto` — request/response models
- `entity` — persistence models
- `security` — JWT filter, user details, utilities
- `config` — Spring Security, OpenAPI, WebSocket, properties
- `exception` — global error handling
- `util` — shared helpers

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for diagrams and [docs/API.md](docs/API.md) for endpoint reference.

## Quick Start (Docker)

1. Copy environment template:

```bash
cp .env.example .env
```

2. Set a strong `JWT_SECRET` (minimum 32 characters) in `.env`.

3. Start services:

```bash
docker compose up --build
```

4. Open Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

5. Health check: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

### Sample Users (auto-seeded on first run)

| Email | Password | Role |
|-------|----------|------|
| admin@foodorder.local | ChangeMe123! | ADMIN |
| owner@foodorder.local | ChangeMe123! | RESTAURANT_OWNER |
| customer@foodorder.local | ChangeMe123! | CUSTOMER |

## Local Development (without Docker)

Requirements: JDK 21, Maven 3.9+, MySQL 8.

```bash
export JWT_SECRET=local-dev-only-secret-change-in-production-min-32
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/food_ordering?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
export SPRING_DATASOURCE_USERNAME=foodapp
export SPRING_DATASOURCE_PASSWORD=foodapp_secret

mvn spring-boot:run
```

## Modules

1. **Authentication** — register, login, JWT, BCrypt passwords
2. **User Management** — admin CRUD, profile, role-based lists
3. **Restaurant** — create, update, list
4. **Menu** — add, update, delete food items
5. **Order** — create, cancel, history, status updates
6. **Payment** — mock payment processing and status
7. **Notification** — WebSocket order status broadcasts
8. **Reporting** — order volume and revenue reports

## WebSocket

Connect via SockJS to `/ws/orders` and subscribe to:

- `/topic/orders` — all order updates
- `/topic/orders/{orderId}` — single order updates

## CI/CD Workflows

| Workflow | Purpose |
|----------|---------|
| `.github/workflows/build.yml` | Maven compile & package |
| `.github/workflows/test.yml` | Unit tests |
| `.github/workflows/security-scan.yml` | Dependency analysis + CodeQL |

## Security

- BCrypt password hashing (strength 12)
- JWT bearer authentication
- Method-level `@PreAuthorize` authorization
- Jakarta Bean Validation on inputs
- Secrets via environment variables only (see `.env.example`)
- Centralized exception handling

## License

Apache 2.0 (sample project for analysis tooling).
