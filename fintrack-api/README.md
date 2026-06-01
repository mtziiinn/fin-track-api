# FinTrack API

A production-grade Personal Finance Management REST API built with Java 21 and Spring Boot 3.2.5.

## Technologies

- Java 21
- Spring Boot 3.2.5
- Spring Security (JWT + Refresh Token)
- Spring Data JPA + Hibernate
- MySQL 8
- Lombok
- Maven
- Docker + Docker Compose

## Project Structure

```
src/main/java/com/fintrack/
├── config/          SecurityConfig, WebConfig
├── controller/      AuthController, TransactionController, GoalController, ReportController, UserController
├── dto/
│   ├── request/     RegisterRequest, LoginRequest, RefreshTokenRequest, TransactionRequest,
│   │                GoalRequest, DepositRequest, UpdateUserRequest, ChangePasswordRequest
│   └── response/    AuthResponse, UserResponse, TransactionResponse, GoalResponse,
│                    MonthlyReportResponse, SummaryResponse, ErrorResponse
├── entity/          User, Transaction, Goal, RefreshToken
├── enums/           TransactionType, Category
├── exception/       GlobalExceptionHandler, ResourceNotFoundException, BusinessException
├── repository/      UserRepository, TransactionRepository, GoalRepository, RefreshTokenRepository
├── security/        JwtService, JwtAuthenticationFilter, UserDetailsServiceImpl
└── service/         AuthService, TransactionService, GoalService, ReportService, UserService
```

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `DB_HOST` | MySQL host | `localhost` |
| `DB_PORT` | MySQL port | `3306` |
| `DB_NAME` | Database name | `fintrack_db` |
| `DB_USERNAME` | Database user | `root` |
| `DB_PASSWORD` | Database password | `root` |
| `JWT_SECRET` | JWT secret key (Base64, 256-bit min) | (provided default) |
| `JWT_EXPIRATION` | Access token expiration in ms | `86400000` (24h) |
| `JWT_REFRESH_EXPIRATION` | Refresh token expiration in ms | `604800000` (7d) |

## Running Locally

### With Docker (recommended)

```bash
cp .env.example .env
# Edit .env with your values
docker compose up -d
```

The API will be available at `http://localhost:8080`.

### Without Docker

**Prerequisites:** Java 21, Maven, running MySQL instance.

```bash
cp .env.example .env
# Edit .env with your MySQL credentials and secrets

export $(cat .env | xargs)
mvn spring-boot:run
```

---

## API Reference

All authenticated routes require the header:
```
Authorization: Bearer <accessToken>
```

---

### Auth — `/api/auth`

#### POST /api/auth/register

**Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secret123"
}
```

**Response `201`:**
```json
{
  "accessToken": "eyJ...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "createdAt": "2025-06-01T12:00:00",
    "updatedAt": "2025-06-01T12:00:00"
  }
}
```

#### POST /api/auth/login

**Request:**
```json
{
  "email": "john@example.com",
  "password": "secret123"
}
```

**Response `200`:** Same as register.

#### POST /api/auth/refresh

**Request:**
```json
{
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Response `200`:** Same as register.

#### POST /api/auth/logout

**Request:**
```json
{
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Response `204`:** No content.

---

### Transactions — `/api/transactions` (authenticated)

#### GET /api/transactions

Query params (all optional): `type` (INCOME|EXPENSE), `category`, `startDate` (yyyy-MM-dd), `endDate` (yyyy-MM-dd), `page`, `size`, `sort`.

**Response `200`:**
```json
{
  "content": [
    {
      "id": 1,
      "description": "Monthly salary",
      "amount": 5000.00,
      "type": "INCOME",
      "category": "SALARY",
      "transactionDate": "2025-06-01",
      "notes": null,
      "createdAt": "2025-06-01T12:00:00",
      "updatedAt": "2025-06-01T12:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "number": 0,
  "size": 10
}
```

#### GET /api/transactions/{id}

**Response `200`:** Single `TransactionResponse` object.

#### POST /api/transactions

**Request:**
```json
{
  "description": "Supermarket",
  "amount": 150.00,
  "type": "EXPENSE",
  "category": "FOOD",
  "transactionDate": "2025-06-01",
  "notes": "Weekly groceries"
}
```

**Response `201`:** Created `TransactionResponse`.

#### PUT /api/transactions/{id}

**Request:** Same as POST.

**Response `200`:** Updated `TransactionResponse`.

#### DELETE /api/transactions/{id}

**Response `204`:** No content.

---

### Goals — `/api/goals` (authenticated)

#### GET /api/goals

Query params: `page`, `size`, `sort`.

**Response `200`:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Emergency Fund",
      "description": "6 months of expenses",
      "targetAmount": 18000.00,
      "currentAmount": 4500.00,
      "progressPercentage": 25.0,
      "deadline": "2025-12-31",
      "completed": false,
      "createdAt": "2025-01-01T10:00:00",
      "updatedAt": "2025-06-01T10:00:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "number": 0,
  "size": 10
}
```

#### GET /api/goals/{id}

**Response `200`:** Single `GoalResponse`.

#### POST /api/goals

**Request:**
```json
{
  "title": "Emergency Fund",
  "description": "6 months of expenses",
  "targetAmount": 18000.00,
  "deadline": "2025-12-31"
}
```

**Response `201`:** Created `GoalResponse`.

#### PUT /api/goals/{id}

**Request:** Same as POST.

**Response `200`:** Updated `GoalResponse`.

#### PATCH /api/goals/{id}/deposit

**Request:**
```json
{
  "amount": 500.00
}
```

**Response `200`:** Updated `GoalResponse` with new `currentAmount` and `progressPercentage`.

#### DELETE /api/goals/{id}

**Response `204`:** No content.

---

### Reports — `/api/reports` (authenticated)

#### GET /api/reports/monthly?year=2025&month=6

**Response `200`:**
```json
{
  "year": 2025,
  "month": 6,
  "totalIncome": 5000.00,
  "totalExpense": 1800.00,
  "balance": 3200.00,
  "expensesByCategory": {
    "FOOD": 400.00,
    "TRANSPORT": 200.00,
    "HOUSING": 1200.00
  },
  "incomesByCategory": {
    "SALARY": 5000.00
  }
}
```

#### GET /api/reports/summary

**Response `200`:**
```json
{
  "totalBalance": 12500.00,
  "totalTransactions": 48,
  "activeGoals": 2,
  "completedGoals": 1
}
```

---

### Users — `/api/users` (authenticated)

#### GET /api/users/me

**Response `200`:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "createdAt": "2025-01-01T10:00:00",
  "updatedAt": "2025-06-01T10:00:00"
}
```

#### PUT /api/users/me

**Request:**
```json
{
  "name": "John Smith"
}
```

**Response `200`:** Updated `UserResponse`.

#### PUT /api/users/me/password

**Request:**
```json
{
  "currentPassword": "secret123",
  "newPassword": "newSecret456"
}
```

**Response `204`:** No content.

---

## Error Responses

All errors follow the standard structure:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2025-06-01T12:00:00",
  "errors": {
    "email": "Invalid email format",
    "password": "Password must have at least 6 characters"
  }
}
```

| HTTP Status | Cause |
|---|---|
| 400 | Validation error or business rule violation |
| 401 | Invalid or missing credentials |
| 404 | Resource not found |
| 500 | Unexpected server error |

## Available Categories

**Expense:** `FOOD`, `TRANSPORT`, `HEALTH`, `EDUCATION`, `ENTERTAINMENT`, `HOUSING`, `CLOTHING`, `TECHNOLOGY`, `OTHER_EXPENSE`

**Income:** `SALARY`, `FREELANCE`, `INVESTMENT`, `GIFT`, `OTHER_INCOME`
