# EduTrack — Classroom & Student Management System

A production-ready REST API built with **Spring Boot 3**, **MongoDB**, and **JWT Authentication** for managing students and batches in an educational institute.

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Core Language |
| Spring Boot | 3.5.x | Application Framework |
| Spring Security | 6.x | Authentication & Authorization |
| JWT (jjwt) | 0.12.6 | Stateless Token Auth |
| MongoDB | 7.x | NoSQL Database |
| Swagger / OpenAPI | 2.x | API Documentation |
| Lombok | Latest | Boilerplate Reduction |
| JUnit 5 + Mockito | Latest | Unit Testing |
| Maven | 3.x | Build Tool |

---

## Features

- **JWT Authentication** — Register, login, get a token, use it on all protected endpoints
- **Role-Based Access Control** — `ROLE_ADMIN` can create/update/delete; `ROLE_USER` can only read
- **Student Management** — Full CRUD with pagination, sorting, search by name, filter by batch
- **Batch Management** — Full CRUD with pagination, sorting, search by name
- **Soft Delete** — Deleted students/batches are marked inactive, never permanently removed
- **Cascade Soft Delete** — Deleting a batch automatically soft-deletes all its students
- **Audit Fields** — Every record tracks `createdAt` and `updatedAt` automatically
- **Input Validation** — `@NotBlank`, `@Email`, `@Pattern` on all request DTOs
- **Global Exception Handling** — Centralized `@ControllerAdvice` for consistent error responses
- **Swagger UI** — Interactive API docs at `/swagger-ui.html`
- **Unit Tests** — JUnit 5 + Mockito tests for `StudentService` and `BatchService`

---

## Project Structure

```
src/
├── main/java/com/EduTrack/Classroom/StudentManagementSystem/
│   ├── Application.java              # Entry point (@EnableMongoAuditing)
│   ├── config/
│   │   └── SwaggerConfig.java        # OpenAPI / Swagger configuration
│   ├── controller/
│   │   ├── AuthController.java       # Register, Login, Register-Admin
│   │   ├── StudentController.java    # Student CRUD endpoints
│   │   └── BatchController.java      # Batch CRUD endpoints
│   ├── service/
│   │   ├── StudentService.java       # Student business logic
│   │   ├── BatchService.java         # Batch business logic
│   │   └── CustomUserDetailsService.java  # Spring Security user loader
│   ├── entity/
│   │   ├── StudentEntity.java        # Student MongoDB document
│   │   ├── BatchEntity.java          # Batch MongoDB document
│   │   └── UserEntity.java           # User MongoDB document
│   ├── DTO/
│   │   ├── StudentRequestDTO.java    # Student input (with validations)
│   │   ├── StudentResponseDTO.java   # Student output (with audit fields)
│   │   ├── BatchRequestDTO.java      # Batch input (with validations)
│   │   ├── BatchResponseDTO.java     # Batch output (with audit fields)
│   │   └── AuthRequestDTO.java       # Login/Register input
│   ├── repository/
│   │   ├── StudentRepository.java    # MongoDB queries for students
│   │   ├── BatchRepository.java      # MongoDB queries for batches
│   │   └── UserRepository.java       # MongoDB queries for users
│   ├── security/
│   │   ├── SecurityConfig.java       # Spring Security configuration
│   │   ├── JwtUtil.java              # JWT generate/validate/extract
│   │   └── JwtAuthFilter.java        # JWT filter (runs on every request)
│   ├── Exception/
│   │   ├── GlobalExceptionHandler.java   # @ControllerAdvice
│   │   ├── StudentNotFoundException.java
│   │   ├── BatchNotFoundException.java
│   │   ├── DuplicateEmailException.java
│   │   └── DuplicateBatchException.java
│   └── response/
│       └── ApiResponse.java          # Wrapper for all API responses
└── test/
    └── service/
        ├── StudentServiceTest.java   # 10 unit tests for StudentService
        └── BatchServiceTest.java     # 10 unit tests for BatchService
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- MongoDB running on `localhost:27017`

### Run the Application

```bash
# Clone the repo
git clone https://github.com/your-username/EduTrack.git

# Navigate to project
cd Classroom-StudentManagementSystem

# Run
./mvnw spring-boot:run
```

Application starts on **http://localhost:8081**

---

## API Endpoints

### Authentication (`/auth`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a new USER |
| POST | `/auth/login` | Public | Login and get JWT token |
| POST | `/auth/register-admin` | ADMIN only | Register a new ADMIN |

### Students (`/students`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/students` | ADMIN | Create a student |
| GET | `/students` | ADMIN, USER | Get all students (paginated) |
| GET | `/students/{id}` | ADMIN, USER | Get student by ID |
| GET | `/students/batch/{batchName}` | ADMIN, USER | Get students by batch |
| GET | `/students/search?name=` | ADMIN, USER | Search student by name |
| PUT | `/students/{id}` | ADMIN | Update a student |
| DELETE | `/students/{id}` | ADMIN | Soft-delete a student |

### Batches (`/batches`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/batches` | ADMIN | Create a batch |
| GET | `/batches` | ADMIN, USER | Get all batches (paginated) |
| GET | `/batches/{id}` | ADMIN, USER | Get batch by ID |
| GET | `/batches/search?name=` | ADMIN, USER | Search batch by name |
| PUT | `/batches/{id}` | ADMIN | Update a batch |
| DELETE | `/batches/{id}` | ADMIN | Soft-delete a batch (cascades to students) |

### Pagination Parameters (GET all endpoints)

| Param | Default | Description |
|---|---|---|
| `page` | 0 | Page number (0-indexed) |
| `size` | 10 | Records per page |
| `sortBy` | name / batchName | Field to sort by |
| `direction` | asc | `asc` or `desc` |

---

## How to Use the API

### Step 1 — Register a user
```json
POST /auth/register
{
  "username": "admin1",
  "password": "admin123"
}
```

### Step 2 — Login and get token
```json
POST /auth/login
{
  "username": "admin1",
  "password": "admin123"
}
// Response: { "data": "eyJhbGci..." }
```

### Step 3 — Use the token
Add header to all protected requests:
```
Authorization: Bearer eyJhbGci...
```

---

## API Response Format

All responses follow a consistent wrapper format:

**Success:**
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": { ... }
}
```

**Error:**
```json
{
  "success": false,
  "message": "Student not found with id: abc123",
  "data": null
}
```

---

## Running Tests

```bash
./mvnw test
```

Tests cover:
- Happy path (create, get, update, delete, search)
- Duplicate email / batch name validation
- Soft delete verification (hard delete never called)
- Inactive record handling
- Cascade soft delete (batch delete → students deactivated)

---

## Swagger UI

After starting the app, open:
```
http://localhost:8081/swagger-ui.html
```

Click **Authorize 🔒**, paste your JWT token, and test all endpoints interactively.

---

## Author

**Ujwal**  
Spring Boot | Java | MongoDB  
