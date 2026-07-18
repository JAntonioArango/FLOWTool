# <span style="color: #4169E1;">FLOWTool</span>

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.3-brightgreen)
![Java](https://img.shields.io/badge/Java-21-blue)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0-orange)
![H2](https://img.shields.io/badge/H2-In--Memory-lightgrey)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Templates-green)
![Spring Security](https://img.shields.io/badge/Spring%20Security-Enabled-red)

A Spring Boot application for managing manufacturing workflows — tracking work orders, employee activity, production efficiency and non-conformances — with MySQL/H2 persistence and a Thymeleaf-based web UI.

## <span style="color: #2E8B57;">Overview</span>

FLOWTool models a manufacturing shop floor: areas contain procedures, procedures are performed on project machines against work orders (`Op`), and each unit of work has a defined production standard (`Quota`, in seconds per unit). Employees log daily activity against work orders, which is used to compute productive time and overall efficiency. Defects can be raised as non-conformances (`Nc`) against work orders. <br>
The application ships with both a MySQL-backed Docker setup for production-like usage and an in-memory H2 profile for quick local development, and includes Excel import/export for bulk data operations.

## <span style="color: #2E8B57;">Features</span>

- **Work Order Management**: Track `Op` (work orders) with priority, state (`PENDING`/`IN_PROGRESS`/`COMPLETED`) and quantity
- **Activity Tracking**: Log employee time against a work order, procedure and machine, capturing productive minutes and real quantity produced
- **Daily Reports**: One report per employee per day, storing hours/minutes worked
- **Efficiency Indicators**: Company-wide and per-employee efficiency computed from productive hours vs. hours worked
- **Non-Conformance (NC) Tracking**: Record defects against work orders
- **Quota Management**: Define seconds-per-unit production standards per procedure/machine combination
- **Excel Import/Export**: Bulk upload via Excel, plus CSV export of work orders, activities, NCs and reference data
- **User Management & Roles**: Admin and standard user roles with BCrypt-hashed credentials
- **Authentication**: Form-based login secured with Spring Security
- **Internationalization**: Cookie-based locale switching via `?lang=xx`
- **Caching**: Cached reads for daily reports and users, with eviction on writes
- **Database Seeding**: Idempotent startup seeding of demo data (users, areas, machines, employees, ops, etc.)
- **Centralized Exception Handling**: Consistent validation and not-found error responses

## <span style="color: #2E8B57;">Technology Stack</span>

- **<span style="color: #4169E1;">Java 21</span>**
- **<span style="color: #4169E1;">Spring Boot 3.5.3</span>**
- **<span style="color: #4169E1;">Spring Data JPA</span>**
- **<span style="color: #4169E1;">Spring Data JDBC</span>**
- **<span style="color: #4169E1;">Spring Security</span>**
- **<span style="color: #4169E1;">Thymeleaf</span>**
- **<span style="color: #4169E1;">MySQL 8.0</span>**
- **<span style="color: #4169E1;">H2 Database</span>**
- **<span style="color: #4169E1;">Apache POI</span>**
- **<span style="color: #4169E1;">Spring Boot Validation</span>**
- **<span style="color: #4169E1;">Spring Boot Cache</span>**
- **<span style="color: #4169E1;">Lombok</span>**
- **<span style="color: #4169E1;">Maven</span>**
- **<span style="color: #4169E1;">Docker</span>**

## <span style="color: #2E8B57;">Domain Model</span>

The core manufacturing workflow flows through these entities:

```
Area → Procedure → ProjectMachine → Op (work order)
                 → Quota (seconds per unit standard)
Employee → DailyReport (one per employee per day) → Activity (individual work entries)
Defect → Nc (non-conformance)
```

- **`Op`**: a work order with an `opNumber` (1–200,000), an `OpState` and an `OpPriority`
- **`Activity`**: links an employee to an `Op` + `Procedure` + `ProjectMachine` on a given date, storing `time` (minutes) and `realQuantity`
- **`DailyReport`**: unique per `(employee, date)`, storing `hoursWorked`
- **`Quota`**: defines `secondsPerUnit` for a `Procedure` + `ProjectMachine` combination

### <span style="color: #2E8B57;">Efficiency Calculation</span>

`EfficiencyData` is computed via JPQL in `ActivityRepository`:

- **totalHours** = `SUM(DailyReport.hoursWorked)` for the date range
- **productiveHours** = `SUM(Activity.productiveMinutes) / 60`
- **efficiency** = `productiveHours / totalHours * 100`

## <span style="color: #2E8B57;">Prerequisites</span>

- Docker
- Java 21
- Maven (or the bundled `mvnw` wrapper)

## <span style="color: #2E8B57;">How to Run</span>

### Option 1 — Docker Compose (MySQL)

1. Clone the repository
2. Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD` on a `.env` file
3. Run:
   ```bash
   docker-compose up
   ```

### Option 2 — Local with H2 (no Docker needed)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

H2 console available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:flowtooldb`, user: `sa`, no password).

The application will be available at `http://localhost:8080`.

## <span style="color: #2E8B57;">Build</span>

```bash
./mvnw clean package
./mvnw clean package -DskipTests   # faster, used in Docker
```

## <span style="color: #2E8B57;">Testing</span>

```bash
./mvnw test
./mvnw test -Dtest=ClassName       # single test class
```

## <span style="color: #2E8B57;">API Endpoints</span>

### Excel Import/Export — Base URL: `/api/excel`

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/upload` | Import Ops, Activities, NCs and reference data from an Excel file | `ROLE_ADMIN` |
| GET | `/export/ops-activities-ncs` | CSV export of Ops, Activities and NCs | `ROLE_ADMIN` |
| GET | `/export/other-entities` | CSV export of reference data (Areas, Employees, Machines, Procedures, ProjectMachines, Quotas, Users) | `ROLE_ADMIN` |

### Web Controllers

The application is primarily driven through Thymeleaf-rendered pages served by `*WebController` classes, covering Areas, Employees, Machines, Procedures, Projects, Project Machines, Quotas, Defects, NCs, Work Orders (`/wip`), Users, and Indicators/Efficiency dashboards.

## <span style="color: #2E8B57;">Configuration</span>

### Environment Variables (`.env`)

- `ADMIN_USERNAME` / `ADMIN_PASSWORD`: seeded admin credentials
- `MYSQL_ROOT_PASSWORD`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`: MySQL container config
- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`: Spring Boot datasource connecting to the `mysql` Docker service

### Profiles

| Profile | Database | Notes |
|---------|----------|-------|
| *(default)* | MySQL via env vars | `application.yml` |
| `h2` | In-memory H2 | `application-h2.yml`, H2 console enabled |
| `test` | — | Skips `DataPopulationService` |
| `prod` | MySQL | Set by Docker Compose |

## <span style="color: #2E8B57;">Security</span>

- Form-login based authentication via Spring Security
- All routes require authentication except `/login`, `/h2-console/**`
- `/users/**`, `/api/excel/**` and `/api/admin/**` require `ROLE_ADMIN`
- CSRF protection enabled everywhere except `/h2-console/**`
- Passwords hashed with BCrypt via `CustomUserDetailsService`

## <span style="color: #2E8B57;">Database Seeding</span>

`DataPopulationService` runs on startup (skipped under the `test` profile) and idempotently seeds users, areas, machines, procedures, project machines, employees, defects, quotas, ops and NCs using `JdbcTemplate`.

## <span style="color: #2E8B57;">Internationalization</span>

Locale is resolved from a cookie (`lang`, default `en`). Append `?lang=xx` to any request to switch language.

## <span style="color: #2E8B57;">Docker Support</span>

### Build and Run

```bash
# Build the application jar
./mvnw clean package -DskipTests

# Build Docker image
docker build -t flowtool .

# Run full stack (app + MySQL) with Docker Compose
docker-compose up
```

The `Dockerfile` uses a multi-stage build (`eclipse-temurin:21-jdk` for building, `eclipse-temurin:21-jre` for runtime), runs as a non-root `spring` user, and exposes port `8080` with a health check against `/actuator/health`.

## <span style="color: #2E8B57;">Development Notes</span>

- Layered architecture: `controllers` → `services` → `repositories` → `entities`
- `*WebController` classes render Thymeleaf views; `*Controller`/`ExcelController` classes serve JSON/REST under `/api/**`
- `IndicatorService` interface is implemented by `IndicatorServiceImpl`, delegating to `ActivityRepository` JPQL queries for efficiency data
- `@EnableCaching` backs the `dailyReports` and `users` caches, with eviction on all write operations
- CSV export sanitizes every string field (`sanitizeCsv()`) to escape quotes and neutralize formula-injection characters (`=`, `+`, `-`, `@`, tab, CR)
- Centralized exception handling via `GlobalExceptionHandler`: validation errors return 400 with a `{field: message}` map, missing entities return 404
