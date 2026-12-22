# Module 2: Student Management — API Reference & Postman Testing

Base URL: `http://localhost:8080`

All endpoints require a valid JWT Bearer token belonging to an active user with the `STUDENT` role:
```text
Authorization: Bearer <jwt-token>
```

---

## 1. Create Student Profile (`POST /api/student/profile`)

Creates the profile for the currently authenticated student. Only permitted if no profile exists for this user.

### Request Headers
| Header | Value | Description |
| :--- | :--- | :--- |
| `Authorization` | `Bearer <token>` | Student JWT |
| `Content-Type` | `application/json` | Request payload format |

### Request Body
```json
{
  "rollNumber": "CS2026-001",
  "phoneNumber": "+1-555-123-4567",
  "branch": "Computer Science",
  "graduationYear": 2026,
  "cgpa": 9.25,
  "activeBacklogs": 0,
  "dateOfBirth": "2003-07-21"
}
```

### Validation Rules
- `rollNumber`: Mandatory, not blank, 2–50 characters.
- `phoneNumber`: Optional/format-validated (7–20 characters, digits and standard telephone symbols `+ - ()`).
- `branch`: Mandatory, not blank, 2–100 characters.
- `graduationYear`: Optional, reasonable range (1950–2100).
- `cgpa`: Optional, range `0.00` to `10.00`, maximum 2 decimal places.
- `activeBacklogs`: Optional, non-negative integer ($\ge 0$).
- `dateOfBirth`: Optional, must be in the past (`@Past`).

### Responses
- `201 Created`:
  ```json
  {
    "studentId": 1,
    "userId": 5,
    "name": "Alex Hunter",
    "email": "alex@example.com",
    "rollNumber": "CS2026-001",
    "phoneNumber": "+1-555-123-4567",
    "branch": "Computer Science",
    "graduationYear": 2026,
    "cgpa": 9.25,
    "activeBacklogs": 0,
    "dateOfBirth": "2003-07-21",
    "createdAt": "2026-11-13T10:00:00",
    "updatedAt": "2026-11-13T10:00:00"
  }
  ```
- `400 Bad Request`: Validation failure on one or more fields.
- `401 Unauthorized`: Missing, invalid, or expired JWT.
- `403 Forbidden`: Authenticated user does not have `STUDENT` role (e.g. `TPO` or `RECRUITER`).
- `409 Conflict`:
  - `A student profile already exists for this account`
  - `A student with this roll number already exists`

---

## 2. Get Current Student Profile (`GET /api/student/profile`)

Retrieves the authenticated student's placement profile.

### Responses
- `200 OK`: Returns `StudentProfileResponse` JSON.
- `401 Unauthorized`: Unauthenticated.
- `403 Forbidden`: Non-student role.
- `404 Not Found`: Profile has not been created yet.

---

## 3. Update Student Profile (`PUT /api/student/profile`)

Updates editable profile attributes. Does not accept or update authentication attributes (`userId`, `email`, `role`, `password`).

### Request Body
```json
{
  "rollNumber": "CS2026-001",
  "phoneNumber": "+1-555-987-6543",
  "branch": "Computer Science & Engineering",
  "graduationYear": 2026,
  "cgpa": 9.40,
  "activeBacklogs": 0,
  "dateOfBirth": "2003-07-21"
}
```

### Responses
- `200 OK`: Returns updated `StudentProfileResponse` JSON.
- `400 Bad Request`: Validation failure.
- `404 Not Found`: Profile not found.
- `409 Conflict`: Attempted roll number change conflicts with another student.

---

## 4. Get Profile Completion Metrics (`GET /api/student/profile/completion`)

Calculates completion percentage across the 7 tracked profile fields.

### Response (`200 OK`)
```json
{
  "completionPercentage": 100,
  "totalFields": 7,
  "completedFields": 7,
  "missingFields": []
}
```

When fields are missing:
```json
{
  "completionPercentage": 29,
  "totalFields": 7,
  "completedFields": 2,
  "missingFields": [
    "phoneNumber",
    "graduationYear",
    "cgpa",
    "activeBacklogs",
    "dateOfBirth"
  ]
}
```

---

## Postman Testing Workflow

1. **Login as Student:**
   `POST {{baseUrl}}/api/auth/login`
   ```json
   {
     "email": "student@example.com",
     "password": "Student@123"
   }
   ```
   Save the returned `token` into environment variable `{{studentToken}}`.

2. **Create Profile:**
   `POST {{baseUrl}}/api/student/profile`
   - Authorization: Bearer `{{studentToken}}`
   - Body: valid `StudentProfileRequest`
   - Expect: `201 Created`

3. **Verify Duplicate Rejection:**
   Repeat the same `POST` call:
   - Expect: `409 Conflict` (`A student profile already exists for this account`).

4. **Get Profile:**
   `GET {{baseUrl}}/api/student/profile`
   - Authorization: Bearer `{{studentToken}}`
   - Expect: `200 OK`

5. **Update Profile:**
   `PUT {{baseUrl}}/api/student/profile`
   - Authorization: Bearer `{{studentToken}}`
   - Body: modified attributes
   - Expect: `200 OK`

6. **Check Completion:**
   `GET {{baseUrl}}/api/student/profile/completion`
   - Authorization: Bearer `{{studentToken}}`
   - Expect: `200 OK`

7. **Verify Role Restriction with TPO / Recruiter Token:**
   Login as a TPO or Recruiter and attempt `GET {{baseUrl}}/api/student/profile`:
   - Expect: `403 Forbidden`.
