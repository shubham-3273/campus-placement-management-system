# Testing Guide

## Backend Automated Tests
Run the complete unit + PostgreSQL integration + E2E suite:
```powershell
$env:DB_PASSWORD="your_postgres_password"
./mvnw test
```

Test suites included (67 tests):
- `CampusPlacementSystemApplicationTests` — Spring context & Flyway validation
- `AuthServiceTest`, `JwtServiceTest`, `AuthControllerIntegrationTest`, `SecurityRoleAccessTest` — Module 1
- `StudentServiceTest`, `StudentControllerIntegrationTest` — Module 2
- `CompanyControllerIntegrationTest` — Module 3
- `JobControllerIntegrationTest` — Module 4
- `EligibilityControllerIntegrationTest` — Module 5
- `ApplicationControllerIntegrationTest` — Module 6 (includes PDF validation & resume access control)
- `RecruitmentControllerIntegrationTest` — Module 7
- `NotificationControllerIntegrationTest` — Module 8 (event dedup & announcements)
- `AnalyticsControllerIntegrationTest` — Module 9
- `EndToEndPlacementFlowTest` — Full journey across all 9 modules

## Frontend Build Verification
```powershell
cd frontend
npm run build
```
Runs strict TypeScript checking (`tsc -b`) and Vite production bundling.
