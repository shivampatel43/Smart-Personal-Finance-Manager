# Smart Personal Finance Manager
**Spring Boot 3 + React | Final Year Project | Shivam Kumar, LPU**

---

## Tech Stack
- **Backend**: Spring Boot 3.2, Spring Security, Spring Data JPA
- **Auth**: JWT (JJWT 0.12.5)
- **Database**: MySQL 8 (H2 for tests)
- **Docs**: Swagger UI (SpringDoc OpenAPI 3)
- **Email**: JavaMailSender + Thymeleaf templates
- **Build**: Maven

---

## Prerequisites
| Tool | Version |
|------|---------|
| Java JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| VS Code | Latest |

### VS Code Extensions to install
- Extension Pack for Java
- Spring Boot Extension Pack
- Spring Boot Dashboard

---

## Setup Steps

### 1. Clone / Open in VS Code
```bash
# Open the project folder in VS Code
code smart-finance-manager
```

### 2. Create MySQL Database
Open MySQL Workbench or terminal:
```sql
CREATE DATABASE finance_db;
```
The app will auto-create all tables on first run (`ddl-auto: update`).

### 3. Configure application.yml
Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    password: YOUR_MYSQL_PASSWORD   # ← change this

  mail:
    username: your-email@gmail.com  # ← your Gmail
    password: your-app-password     # ← Gmail App Password
```

**To get Gmail App Password:**
1. Go to myaccount.google.com → Security → 2-Step Verification → App Passwords
2. Generate a password for "Mail"
3. Paste it in application.yml (not your Gmail login password)

### 4. Run the Application

**Option A — VS Code Spring Boot Dashboard:**
- Open Spring Boot Dashboard in sidebar → click ▶ Run

**Option B — Terminal:**
```bash
mvn spring-boot:run
```

**Option C — Build JAR and run:**
```bash
mvn clean package -DskipTests
java -jar target/smart-finance-manager-1.0.0.jar
```

---

## API Documentation (Swagger UI)
Once running, open:
```
http://localhost:8080/swagger-ui.html
```

---

## Quick API Test (curl / Postman)

### Register
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Shivam Kumar","email":"shivam@test.com","password":"123456"}'
```

### Login (get your JWT token)
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"shivam@test.com","password":"123456"}'
```

### Add a Transaction (use token from login)
```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount":500,"type":"EXPENSE","category":"FOOD","note":"Lunch","date":"2025-05-30"}'
```

### Get Analytics for May 2025
```bash
curl http://localhost:8080/api/v1/analytics/monthly/2025-05 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/auth/register | Register user |
| POST | /api/v1/auth/login | Login, get JWT |
| GET | /api/v1/transactions?page=0&size=20 | Paginated transactions |
| POST | /api/v1/transactions | Add transaction |
| PUT | /api/v1/transactions/{id} | Update transaction |
| DELETE | /api/v1/transactions/{id} | Delete transaction |
| GET | /api/v1/transactions/range?from=&to= | Filter by date range |
| GET | /api/v1/budgets | All budgets |
| POST | /api/v1/budgets | Create budget |
| GET | /api/v1/budgets/month/2025-05 | Budgets for a month |
| PUT | /api/v1/budgets/{id} | Update budget limit |
| DELETE | /api/v1/budgets/{id} | Delete budget |
| GET | /api/v1/goals | All savings goals |
| POST | /api/v1/goals | Create goal |
| POST | /api/v1/goals/{id}/deposit?amount=500 | Add deposit to goal |
| DELETE | /api/v1/goals/{id} | Delete goal |
| GET | /api/v1/analytics/monthly/2025-05 | Monthly summary |
| GET | /api/v1/analytics/last6months | Last 6 months trend |

---

## Transaction Categories
`FOOD, TRANSPORT, SHOPPING, HOUSING, HEALTH, EDUCATION, ENTERTAINMENT, EMI, SALARY, FREELANCE, INVESTMENT, GIFT, OTHER`

---

## Project Structure
```
src/main/java/com/shivam/finance/
├── FinanceApplication.java
├── config/          SecurityConfig, SwaggerConfig
├── controller/      Auth, Transaction, Budget, Goal, Analytics
├── dto/             request/ and response/ DTOs
├── exception/       GlobalExceptionHandler, ResourceNotFoundException
├── model/           User, Transaction, Budget, Goal
├── repository/      JPA repositories
├── scheduler/       MonthlyReportScheduler
├── security/        JwtTokenProvider, JwtAuthFilter, CustomUserDetailsService
└── service/         Auth, Transaction, Budget, Goal, Analytics services
```

---

## Viva Tips
- **JWT Flow**: Every request → JwtAuthFilter → extract token → validate → set SecurityContext
- **Budget Auto-update**: When a transaction is added, the budget's spentAmount is automatically updated
- **Goal Completion**: When savedAmount >= targetAmount, goal status auto-sets to COMPLETED
- **Monthly Scheduler**: @Scheduled(cron="0 0 1 1 * *") — runs 1st of every month at 1am
- **Swagger**: All endpoints documented with @Operation and @Tag annotations
