# Database Design

All schema changes are managed exclusively by **Flyway** (`spring.jpa.hibernate.ddl-auto=validate`).

## Migration History
| Version | File | Tables Created |
| :--- | :--- | :--- |
| V1 | `V1__create_users_table.sql` | `users` |
| V2 | `V2__create_students_table.sql` | `students` |
| V3 | `V3__create_companies_and_recruiters_table.sql` | `companies`, `recruiter_companies` |
| V4 | `V4__create_jobs_table.sql` | `jobs` |
| V5 | `V5__create_eligibility_criteria_table.sql` | `eligibility_criteria` |
| V6 | `V6__create_applications_table.sql` | `applications` |
| V7 | `V7__create_recruitment_tables.sql` | `recruitment_rounds`, `application_rounds` |
| V8 | `V8__create_notifications_and_announcements_tables.sql` | `notifications`, `announcements` |

## Key Relationships (ER Overview)
- `users (1)` — `(0..1) students` (`uk_students_user_id`)
- `users (1)` — `(0..1) recruiter_companies` `(N)` — `(1) companies`
- `companies (1)` — `(N) jobs`
- `students (1)` — `(N) applications` `(N)` — `(1) jobs` (`uk_applications_student_job`)
- `jobs (1)` — `(N) recruitment_rounds`
- `applications (1)` — `(N) application_rounds` `(N)` — `(1) recruitment_rounds` (`uk_app_rounds_app_round`)
- `users (1)` — `(N) notifications` (deduplicated via `uk_notifications_dedup_key`)
- `users (1)` — `(N) announcements`

## Analytics Formula
- **Placement Percentage:**
  - `placedStudents` = `COUNT(DISTINCT student_id)` having at least one application in `SELECTED`, `OFFERED`, or `ACCEPTED`.
  - `placementPercentage` = `totalStudentProfiles == 0 ? 0.0 : round((placedStudents / totalStudentProfiles) * 100, 2)`.
