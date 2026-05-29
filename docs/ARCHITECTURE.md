# Architecture

## System Context

```mermaid
flowchart TB
    Client[Web / Mobile Client]
    API[Spring Boot API]
    MySQL[(MySQL)]
    WS[WebSocket STOMP]

    Client -->|REST + JWT| API
    Client -->|SockJS| WS
    API --> MySQL
    API --> WS
```

## Layered Architecture

```mermaid
flowchart TB
    subgraph presentation [Presentation Layer]
        C[Controllers]
        WS[WebSocket Broker]
    end

    subgraph application [Application Layer]
        S[Services]
        N[NotificationService]
    end

    subgraph domain [Domain Layer]
        E[Entities]
        EN[Enums]
    end

    subgraph infrastructure [Infrastructure Layer]
        R[Repositories]
        SEC[Security / JWT]
        CFG[Configuration]
    end

    C --> S
    S --> R
    S --> N
    N --> WS
    R --> E
    C --> DTO[DTOs]
    SEC --> C
```

## Package Structure

```
com.foodorder.app
├── controller/     REST API
├── service/        Business logic
├── repository/     JPA repositories
├── entity/         JPA entities + enums
├── dto/            API contracts
├── security/       JWT, UserDetails
├── config/         Spring configuration
├── exception/      Error handling
└── util/           Helpers
```

## Security Model

```mermaid
sequenceDiagram
    participant Client
    participant Filter as JwtAuthenticationFilter
    participant Auth as AuthService
    participant API as Protected Controller

    Client->>Auth: POST /api/auth/login
    Auth-->>Client: JWT access token
    Client->>Filter: Authorization: Bearer JWT
    Filter->>API: SecurityContext populated
    API-->>Client: Response
```

| Role | Capabilities |
|------|----------------|
| CUSTOMER | Place orders, pay, view own history |
| RESTAURANT_OWNER | Manage restaurants, menus, restaurant orders |
| ADMIN | User management, reports, full access |

## Data Model

```mermaid
erDiagram
    USER ||--o{ RESTAURANT : owns
    RESTAURANT ||--o{ MENU_ITEM : has
    USER ||--o{ ORDER : places
    RESTAURANT ||--o{ ORDER : receives
    ORDER ||--|{ ORDER_ITEM : contains
    MENU_ITEM ||--o{ ORDER_ITEM : referenced
    ORDER ||--|| PAYMENT : has
```

## Deployment (Docker Compose)

```mermaid
flowchart LR
    subgraph compose [docker-compose]
        API[food-ordering-api:8080]
        DB[mysql:3306]
    end
    API --> DB
```

Environment variables configure datasource and JWT — no secrets in source code.
