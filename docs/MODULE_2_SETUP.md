# Module 2: Setup, Verification & Run Guide

## Prerequisites
- **Java 21+**
- **PostgreSQL** running locally with database `campus-placement-system`
- Module 1 configured and operational

## Environment Configuration
Ensure your environment variables or IntelliJ Run Configuration match `.env.example`:
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/campus-placement-system"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="your_generated_32_plus_char_secret"
$env:JWT_EXPIRATION="86400000"
```

## Running the Application
```powershell
./mvnw spring-boot:run
```
On startup:
1. Flyway detects `V2__create_students_table.sql`.
2. Flyway executes migration `2 - create students table`.
3. Hibernate validates the `Student` entity against the database schema (`ddl-auto=validate`).
4. Spring Boot binds `/api/student/**` to the authenticated `STUDENT` role.

## Running Tests
Run all unit and integration tests (including Module 1 and Module 2):
```powershell
$env:DB_PASSWORD="your_postgres_password"
./mvnw test
```
All integration tests run against your local PostgreSQL instance under the `test` profile using isolated `@Transactional` rollbacks.
