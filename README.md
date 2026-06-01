# Hexagonal PIX Transfer System

> **Study project** — a reference implementation of the **Hexagonal Architecture** (Ports & Adapters) pattern in a Java Spring Boot application.

## Purpose

This project exists to serve as a **hands-on reference** for the Ports & Adapters architectural style. Every design decision — from package structure to dependency direction — is intentional and meant to illustrate how to isolate domain logic from infrastructure concerns.

It is **not** production software; it prioritizes clarity and educational value over feature completeness.

## Tech Stack

| Category | Technology |
|---|---|
| Language | Java 17 |
| Build | Maven (wrapper) |
| Framework | Spring Boot 3.4 |
| Web | Spring Web (REST) |
| Persistence | Spring Data JPA |
| Validation | Jakarta Bean Validation |
| Database | H2 (in-memory) |
| Testing | JUnit 5 |

## Architecture: Ports & Adapters (Hexagonal)

The application is divided into three concentric layers, each with a strict dependency rule: **dependencies point inward**.

```
┌─────────────────────────────────────────────┐
│                  adapters/                   │  ← infrastructure
│  ┌─────────────┐  ┌──────────────────────┐  │
│  │ adapter/in/  │  │    adapter/out/      │  │
│  │ (REST, Web)  │  │ (JPA, H2, SpringData)│  │
│  └──────┬───────┘  └──────────┬───────────┘  │
├─────────┼─────────────────────┼──────────────┤
│         ▼                     ▲              │
│  ┌──────────────┐  ┌──────────────────┐      │
│  │  port/in/    │  │    port/out/     │      │  ← application (ports)
│  │ (use cases)  │  │  (repositories)  │      │
│  └──────┬───────┘  └──────────────────┘      │
├─────────┼────────────────────────────────────┤
│         ▼                                    │
│  ┌──────────────────────────────────┐        │
│  │           domain/                │        │  ← domain (core)
│  │  (entities, value objects,       │        │
│  │   business rules, exceptions)    │        │
│  └──────────────────────────────────┘        │
└─────────────────────────────────────────────┘
```

### Layer breakdown

#### 1. Domain (`application/domain/`)

Pure Java objects. **No framework annotations** — no Spring, no JPA, no Jackson. Contains business logic, invariants, and domain exceptions.

- `Account` — aggregate with `debit()`, `credit()`, `hasSufficientBalance()` methods
- `Transfer` — entity with `complete()`, `fail()`, `reject()` state transitions
- `PaymentStatus` — value object (enum)

#### 2. Ports (`application/port/`)

Technology-agnostic contracts that define **what the application does** (inbound) and **what it needs from the outside world** (outbound).

**Inbound (Driving) Ports**
- `IPixTransferUseCase` — the single use case: execute a PIX transfer

**Outbound (Driven) Ports**
- `IAccountRepositoryPort` — load and persist accounts
- `TransferRepositoryPort` — load and persist transfers

#### 3. Adapters (`adapter/`)

Concrete implementations that connect the application to real infrastructure.

**Inbound (Driving) Adapters**
- `PixController` — REST endpoint `POST /api/pix/transfers`
- `GlobalExceptionHandler` — maps domain exceptions to HTTP status codes (400, 404, 422)

**Outbound (Driven) Adapters**
- `AccountRepositoryAdapter` — implements `IAccountRepositoryPort` using Spring Data JPA
- `TransferRepositoryAdapter` — implements `TransferRepositoryPort` using Spring Data JPA
- Entity classes (`AccountJpaEntity`, `TransferJpaEntity`) are kept **inside** the adapter layer so the domain stays pure

#### 4. Application Service (`application/service/`)

`PixTransferUseCase` orchestrates the business flow: it validates the request, loads accounts through the outbound port, applies domain logic (debit/credit), and persists the result. It depends **only** on ports and domain objects — never on adapters.

### Dependency rule in practice

```
domain/         → depends on nothing (only Java + Lombok)
port/           → depends only on domain/
service/        → depends on port/ + domain/
adapter/        → depends on port/ + domain/  (implements port interfaces)
```

No class in an inner layer ever references a class in an outer layer. This is what makes the architecture hexagonal.

## Project structure

```
com.api.hexagonal_pix_transfer_system
│
├── adapter/
│   ├── in/
│   │   ├── PixController.java
│   │   └── GlobalExceptionHandler.java
│   └── out/
│       ├── AccountRepositoryAdapter.java
│       ├── TransferRepositoryAdapter.java
│       ├── DataSeeder.java
│       ├── entity/
│       │   ├── AccountJpaEntity.java
│       │   └── TransferJpaEntity.java
│       └── repository/
│           ├── AccountJpaRepository.java
│           └── TransferJpaRepository.java
│
└── application/
    ├── domain/
    │   ├── Account.java
    │   ├── Transfer.java
    │   ├── PaymentStatus.java
    │   └── exception/
    │       ├── AccountNotFoundException.java
    │       ├── InsufficientBalanceException.java
    │       └── TransferValidationException.java
    ├── port/
    │   ├── in/
    │   │   ├── IPixTransferUseCase.java
    │   │   ├── TransferRequestDto.java
    │   │   └── TransferResponseDto.java
    │   └── out/
    │       ├── IAccountRepositoryPort.java
    │       └── TransferRepositoryPort.java
    └── service/
        └── PixTransferUseCase.java
```

## Getting started

### Prerequisites

- Java 17+
- Maven Wrapper included (no Maven installation needed)

### Run the application

```bash
./mvnw spring-boot:run
```

The app starts with an in-memory H2 database. Three test accounts are seeded automatically on startup:

| Holder       | Pix Key         | Balance  |
|------------- |-----------------|----------|
| Alice Silva  | alice@pix.com   | 5,000.00 |
| Bruno Costa  | bruno@pix.com   | 2,000.00 |
| Carla Souza  | carla@pix.com   | 0.00     |

### Making a transfer

```bash
curl -X POST http://localhost:8080/api/pix/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "payerPixKey": "alice@pix.com",
    "receiverPixKey": "bruno@pix.com",
    "amount": 100.00
  }'
```

### Useful endpoints

| URL | Description |
|---|---|
| `http://localhost:8080/api/pix/transfers` | `POST` — create a PIX transfer |
| `http://localhost:8080/h2-console` | H2 database console (JDBC URL: `jdbc:h2:mem:pixdb`) |

### Running tests

```bash
./mvnw test
```

## Key design decisions

- **JPA entities stay in the adapter layer** — the domain model (`Account`, `Transfer`) is plain Java with no JPA annotations. Mappers (`toDomain()` / `toEntity()`) in the adapter classes bridge the two worlds.
- **No JPA relationships in the domain** — `TransferJpaEntity` stores only foreign key IDs (`payerAccountId`, `receiverAccountId`) rather than `@ManyToOne` references, keeping persistence concerns out of the port interfaces.
- **A single use case** — the app exposes exactly one business operation (`POST /api/pix/transfers`). This keeps the educational scope manageable while demonstrating the full hexagonal flow.
- **Transactional boundary at the service layer** — `@Transactional` lives on `PixTransferUseCase`, not on repositories or controllers.

## Further reading

- [Hexagonal Architecture (Alistair Cockburn)](https://alistair.cockburn.us/hexagonal-architecture/)
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Ports & Adapters pattern overview](https://herbertograca.com/2017/09/14/ports-adapters-architecture/)
