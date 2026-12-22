# Setup Guide

## Prerequisites
- Java 21+
- PostgreSQL 14+ (database named `campus-placement-system`)
- Node.js 20+ & npm 10+

## Environment Variables
Copy `.env.example` for reference and export values in your shell or IntelliJ Run Configuration (never commit `.env`):
- `DB_URL` — `jdbc:postgresql://localhost:5432/campus-placement-system`
- `DB_USERNAME` — `postgres`
- `DB_PASSWORD` — your PostgreSQL password
- `JWT_SECRET` — strong random secret (minimum 32 characters, generate via `openssl rand -base64 48`)
- `JWT_EXPIRATION` — milliseconds (e.g., `86400000` for 24 hours)
- `CORS_ALLOWED_ORIGINS` — comma-separated frontend origins (default `http://localhost:5173,http://127.0.0.1:5173`)
- `RESUME_UPLOAD_DIR` — directory for PDF resumes (default `uploads/resumes`)
- `MAX_RESUME_SIZE_MB` — max PDF upload size in MB (default `5`)
- `DEV_SEED_PASSWORD` — password used only when `spring.profiles.active=dev`

## Starting PostgreSQL
On Windows, ensure service `postgresql-x64-18` (or your installed version) is running and create database `campus-placement-system` in pgAdmin or `psql`.

## Starting the Backend
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/campus-placement-system"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="your_32_plus_char_random_secret"
$env:JWT_EXPIRATION="86400000"
$env:DEV_SEED_PASSWORD="ChangeMeDev@123"
./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
```
Flyway automatically applies migrations V1–V8 and Hibernate validates the schema on startup.

## Starting the Frontend
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.
