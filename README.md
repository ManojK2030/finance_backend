# Finance Data Processing and Access Control Backend

A production-structured REST API backend built with **Spring Boot 3.2**, **MySQL**, and **JWT authentication** for the Zorvyn Fintech Backend Developer Intern assessment.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.4 |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| Database | MySQL 8.x |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI 2.3 (Swagger UI) |
| Build | Maven |
| Tests | JUnit 5 + Mockito + AssertJ |

---

## Project Structure

```
src/main/java/com/zorvyn/finance/
├── config/
│   ├── DataSeeder.java          # Seeds default users + sample transactions
│   ├── OpenApiConfig.java       # Swagger UI configuration
│   └── SecurityConfig.java      # Spring Security filter chain + role rules
├── controller/
│   ├── AuthController.java      # POST /api/auth/login
│   ├── DashboardController.java # GET  /api/dashboard/**
│   ├── TransactionController.java
│   └── UserController.java
├── dto/
│   ├── request/                 # LoginRequest, CreateUserRequest, TransactionRequest ...
│   └── response/                # ApiResponse<T>, AuthResponse, DashboardSummaryResponse ...
├── entity/
│   ├── Transaction.java         # Financial record (soft-delete)
│   └── User.java                # App user (active flag)
├── enums/
│   ├── Role.java                # VIEWER | ANALYST | ADMIN
│   └── TransactionType.java     # INCOME | EXPENSE
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── DuplicateResourceException.java
│   └── ResourceNotFoundException.java
├── repository/
│   ├── TransactionRepository.java  # Custom JPQL aggregates + filters
│   └── UserRepository.java
├── security/
│   ├── CustomUserDetails.java
│   ├── JwtAuthFilter.java
│   ├── JwtUtil.java
│   └── UserDetailsServiceImpl.java
└── service/
    ├── AuthService.java / impl/AuthServiceImpl.java
    ├── DashboardService.java / impl/DashboardServiceImpl.java
    ├── TransactionService.java / impl/TransactionServiceImpl.java
    └── UserService.java / impl/UserServiceImpl.java
```

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.x running on port 3306

### 1. Create the database
```sql
CREATE DATABASE finance_db;
```

### 2. Configure database credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Build and run
```bash
mvn clean install
mvn spring-boot:run
```

### 4. Access Swagger UI
```
http://localhost:8080/swagger-ui.html
```

On first startup the seeder creates these default users:

| Role | Username | Password |
|---|---|---|
| ADMIN | `admin` | `Admin@1234` |
| ANALYST | `analyst` | `Analyst@1234` |
| VIEWER | `viewer` | `Viewer@1234` |

---

## Authentication Flow

All protected endpoints require a **Bearer JWT token** in the `Authorization` header.

**Step 1 — Login:**
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@1234"
}
```

**Step 2 — Use the token:**
```http
GET /api/transactions
Authorization: Bearer <token_from_login>
```

In Swagger UI: click **Authorize** (top right) → paste the token → all requests will include it automatically.

---

## API Reference

### Authentication
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Get JWT token |

### User Management
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/users` | ADMIN | Create user |
| GET | `/api/users` | ADMIN | List all users |
| GET | `/api/users/{id}` | ADMIN | Get user by ID |
| PUT | `/api/users/{id}` | ADMIN | Update user |
| PATCH | `/api/users/{id}/toggle-status` | ADMIN | Activate/deactivate |
| DELETE | `/api/users/{id}` | ADMIN | Delete user |

### Transactions
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/transactions` | ADMIN, ANALYST | Create transaction |
| GET | `/api/transactions` | ALL | List with filters + pagination |
| GET | `/api/transactions/{id}` | ALL | Get by ID |
| PUT | `/api/transactions/{id}` | ADMIN, ANALYST | Update transaction |
| DELETE | `/api/transactions/{id}` | ADMIN | Soft delete |

**Transaction list query params:**
```
?type=INCOME           # filter by INCOME or EXPENSE
&category=Salary       # partial match, case-insensitive
&from=2024-01-01       # start date (yyyy-MM-dd)
&to=2024-12-31         # end date
&page=0&size=20        # pagination
&sortBy=transactionDate&sortDir=desc
```

### Dashboard
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/dashboard/summary` | ANALYST, ADMIN | Full summary |
| GET | `/api/dashboard/trends/monthly?months=6` | ANALYST, ADMIN | Monthly trends |
| GET | `/api/dashboard/trends/weekly?weeks=8` | ANALYST, ADMIN | Weekly trends |

---

## Role-Based Access Control

| Action | VIEWER | ANALYST | ADMIN |
|---|:---:|:---:|:---:|
| View transactions | ✅ | ✅ | ✅ |
| Create/update transactions | ❌ | ✅ | ✅ |
| Delete transactions | ❌ | ❌ | ✅ |
| View dashboard & trends | ❌ | ✅ | ✅ |
| Manage users | ❌ | ❌ | ✅ |

RBAC is enforced at two levels:
1. **URL-level** in `SecurityConfig` — broad rules per path prefix
2. **Method-level** via `@PreAuthorize` annotations on individual controller methods

---

## Key Design Decisions

### Soft Delete
Transactions are never permanently removed from the database. A `deleted = false` flag is set instead. All queries filter `WHERE deleted = false` automatically. This preserves audit history and is standard practice in financial systems.

### BigDecimal for money
All monetary amounts use `BigDecimal` (not `double` or `float`) to avoid floating-point precision errors — critical in financial software.

### Stateless JWT authentication
No server-side sessions. Each request carries a self-contained signed JWT. The server validates the token's signature and expiry on every request.

### Interface + Implementation separation
Every service has an interface (`UserService`) and an implementation (`UserServiceImpl`). This allows easy mocking in tests and clean separation of contract from logic.

### Consistent API response shape
Every endpoint returns `ApiResponse<T>`:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```
Errors always return `success: false` with a clear message, never a raw stack trace.

---

## Running Tests

```bash
mvn test
```

Tests use Mockito (no database required) and cover:
- Login success and bad credentials
- Transaction create, read, update, and soft delete
- User create, duplicate detection, status toggle, not-found

---

## Assumptions

- A "deleted" transaction is excluded from all queries and dashboard totals.
- An inactive user (`active = false`) cannot log in — `isAccountNonLocked()` returns false.
- The JWT expiry is 24 hours (configurable via `app.jwt.expiration-ms`).
- `ddl-auto=update` is used for simplicity — a production setup would use Flyway or Liquibase migrations.
- Only one role per user is supported (no role inheritance).
