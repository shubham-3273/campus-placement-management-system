# Module 2: Student Management — Overview

## Purpose
Module 2 builds upon Module 1 (Authentication and User Management) by providing student placement profile management. It allows authenticated students to create, view, and update their academic and placement profile information, as well as track their profile completion metrics.

## Key Features Implemented
- **1:1 Association with User:** Each student profile is strictly linked to an existing authenticated `User` with role `STUDENT`.
- **Identity Integrity:** Profile operations derive the user identity directly from Spring Security's `SecurityContextHolder`. A student cannot modify their `userId`, `role`, `email`, or `password` through student profile endpoints.
- **Unique Constraints:** The system guarantees that each student user can create at most one profile (`uk_students_user_id`) and that roll numbers are globally unique (`uk_students_roll_number`).
- **Profile Completion Metric:** Provides an exact, non-arbitrary completion percentage based on 7 core fields (`rollNumber`, `phoneNumber`, `branch`, `graduationYear`, `cgpa`, `activeBacklogs`, `dateOfBirth`), returning both the integer percentage and a list of missing fields.
- **Role-Based Protection:** All `/api/student/**` endpoints are strictly reserved for `STUDENT` users. Unauthorized, TPO, or Recruiter requests are rejected with `401 Unauthorized` or `403 Forbidden`.

## Package-by-Feature Structure
```text
com.placement.campus_placement_system.student
├── controller
│   └── StudentController.java          # REST endpoints for /api/student/profile
├── dto
│   ├── request
│   │   ├── StudentProfileRequest.java       # Validated creation payload
│   │   └── StudentProfileUpdateRequest.java # Validated update payload
│   └── response
│       ├── ProfileCompletionResponse.java   # Percentage and missing field names
│       └── StudentProfileResponse.java      # Combined student and user identity DTO
├── entity
│   └── Student.java                    # JPA entity for 'students' table
├── repository
│   └── StudentRepository.java          # Spring Data JPA queries
└── service
    └── StudentService.java             # Business rules, validations & calculations
```

## Profile Completion Calculation
The profile evaluates 7 key fields:
1. `rollNumber` (string, non-blank)
2. `phoneNumber` (string, non-blank)
3. `branch` (string, non-blank)
4. `graduationYear` (integer, non-null)
5. `cgpa` (decimal, non-null)
6. `activeBacklogs` (integer, non-null)
7. `dateOfBirth` (date, non-null)

$$\text{Percentage} = \text{round}\left(\frac{\text{Completed Fields Count}}{7} \times 100\right)$$

- When only `rollNumber` and `branch` are filled: $2 / 7 \approx 29\%$.
- When all 7 fields are populated: $7 / 7 = 100\%$.
- Missing field keys are returned as an array (`["phoneNumber", "graduationYear", ...]`) to guide the student on what needs to be filled.
