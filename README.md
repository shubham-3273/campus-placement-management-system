# Campus Placement Management System

A full-stack, production-quality **Campus Placement Management System** built with **Java 21**, **Spring Boot**, **Spring Security + JWT**, **PostgreSQL + Flyway**, and a **React + TypeScript + Vite + Tailwind CSS + Recharts** web portal.

It manages the complete campus hiring lifecycle across three roles: **Students**, **Recruiters**, and **Training & Placement Officers (TPO)**.

---

## Features & Modules

1. **Module 1 — Authentication & Authorization (`auth/`):** Student registration, login, BCrypt hashing, stateless HS256 JWT authentication, role-based access control (`STUDENT`, `TPO`, `RECRUITER`).
2. **Module 2 — Student Management (`student/`):** 1:1 student academic profiles, profile completion calculation, missing fields tracking, duplicate roll number & profile protection, TPO student directory.
3. **Module 3 — Company & Recruiter Management (`company/`):** Company CRUD, TPO approval/deactivation lifecycle, recruiter onboarding, recruiter self-service company management.
4. **Module 4 — Job Management (`job/`):** Job posting lifecycle (`DRAFT` → `PENDING_APPROVAL` → `APPROVED`/`REJECTED` → `CLOSED`), search/filter/pagination, recruiter ownership isolation.
5. **Module 5 — Eligibility Engine (`eligibility/`):** Reusable backend engine evaluating CGPA, backlogs, eligible branches, graduation year, deadlines, profile completeness, and TPO global placement policies.
6. **Module 6 — Application Management & Resume Upload (`application/`):** Backend-enforced eligibility checks on apply, duplicate prevention, PDF-only magic-byte validated resume upload/download, enforced status state machine, student offer acceptance/decline.
7. **Module 7 — Recruitment Management (`recruitment/`):** Multi-round scheduling (`ONLINE_ASSESSMENT`, `TECHNICAL_INTERVIEW`, `HR_INTERVIEW`, `GROUP_DISCUSSION`, `OTHER`), candidate evaluations, student schedule view, TPO recruitment overview.
8. **Module 8 — Notification & Announcement System (`notification/`):** Internal Spring event-driven deduplicated notifications (`JOB_APPROVED`, `APPLICATION_SUBMITTED`, `APPLICATION_STATUS_CHANGED`, `ROUND_SCHEDULED`, `ROUND_RESULT`, `OFFER_RECEIVED`, `ANNOUNCEMENT`), unread count, mark read/all read.
9. **Module 9 — Placement Analytics & Reporting (`analytics/`):** Database JPQL aggregation for placement rate, branch-wise stats, company-wise hiring, recruitment funnel, and job statistics.
10. **Role-Based React Frontend (`frontend/`):** Responsive dashboards, Recharts visualizations, live backend integration for all three roles.

---

## Tech Stack

- **Backend:** Java 21, Spring Boot (`4.2.0-SNAPSHOT`), Spring Web, Spring Security, Spring Data JPA/Hibernate, JJWT `0.12.6`, Flyway, PostgreSQL, Lombok, Bean Validation, Spring Boot Actuator, Maven.
- **Frontend:** React 19, TypeScript, Vite, Tailwind CSS, React Router, Axios, Recharts, Lucide Icons.
- **Testing:** JUnit 5, Mockito, Spring Boot Test, MockMvc against PostgreSQL.

---

## Quick Start

### 1. Backend
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/campus-placement-system"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="replace-with-random-secret-at-least-32-chars"
$env:JWT_EXPIRATION="86400000"
# Optional: load sample data in dev mode
$env:DEV_SEED_PASSWORD="ChangeMeDev@123"

./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
```
Backend runs at `http://localhost:8080`. Health check: `GET /actuator/health`.

### 2. Frontend
```powershell
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173` (proxies `/api` to `http://localhost:8080`).

### 3. Run Tests
```powershell
$env:DB_PASSWORD="your_postgres_password"
./mvnw test
```

---

## Development Seed Accounts (ONLY with `spring.profiles.active=dev`)
Password is set via `DEV_SEED_PASSWORD` (default fallback in dev profile only: `DevPassword@123`).

| Role | Email |
| :--- | :--- |
| TPO | `tpo@campus.edu` |
| Student | `aarav@campus.edu`, `ananya@campus.edu`, `rohan@campus.edu` |
| Recruiter | `meera@techpulse.example`, `vikram@cloudmatrix.example` |

---

## Documentation
- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Database Design](docs/DATABASE_DESIGN.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Setup Guide](docs/SETUP_GUIDE.md)
- [Testing Guide](docs/TESTING_GUIDE.md)
- [User Guide](docs/USER_GUIDE.md)

## Screenshots
- *Placeholders:*
  - `docs/screenshots/login.png` — Login & Student Registration
  - `docs/screenshots/student-dashboard.png` — Student Dashboard & Jobs
  - `docs/screenshots/recruiter-workspace.png` — Recruiter Jobs, Applicants & Rounds
  - `docs/screenshots/tpo-analytics.png` — TPO Command Center & Recharts Analytics
