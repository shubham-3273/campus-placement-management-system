# System Architecture

## Modular Monolith (Package-by-Feature)
All 9 domain modules run inside a single Spring Boot application sharing one PostgreSQL database with clear package boundaries:

```text
com.placement.campus_placement_system
├── auth/          # Module 1: Users, Roles, Login/Register, JWT Security
├── student/       # Module 2: Student Profiles, Completion, TPO Directory
├── company/       # Module 3: Companies & Recruiter Associations
├── job/           # Module 4: Job Postings & Approval Workflow
├── eligibility/   # Module 5: Reusable Eligibility Engine & Policies
├── application/   # Module 6: Applications, State Machine, PDF Resume Storage
├── recruitment/   # Module 7: Recruitment Rounds & Candidate Evaluations
├── notification/  # Module 8: Event-Driven Notifications & Announcements
├── analytics/     # Module 9: JPQL Placement Aggregations & Reports
├── config/        # SecurityConfig (CORS + JWT), JpaAuditingConfig, SecurityUtils, DevDataSeeder
└── exception/     # GlobalExceptionHandler & Domain Exceptions
```

## Frontend Architecture (`frontend/`)
- **SPA Framework:** React 19 + TypeScript + Vite
- **Routing:** React Router v7 with `<ProtectedRoute roles={[...]} />`
- **State & Auth:** `AuthContext` backed by `GET /api/auth/me` and Axios Bearer JWT interceptor (`sessionStorage`)
- **UI & Charts:** Tailwind CSS, Lucide Icons, Recharts

## Security Design
- Stateless `SessionCreationPolicy.STATELESS` with `HS256` signed JWT tokens.
- Passwords encoded via `BCryptPasswordEncoder`.
- Backend-enforced RBAC:
  - `/api/auth/register`, `/api/auth/login`, `/actuator/health` → Public
  - `/api/student/**` → `STUDENT`
  - `/api/recruiter/**` → `RECRUITER`
  - `/api/tpo/**` → `TPO`
  - `/api/notifications/**`, `/api/announcements`, `/api/applications/{id}/resume` → Authenticated with strict ownership checks
- Horizontal privilege escalation (IDOR) prevented by reading user identity exclusively from `SecurityContextHolder` (`CustomUserDetails`).
- PDF uploads validated for extension, content type, size limit, `%PDF-` magic bytes, UUID server filename, and normalized storage path.
