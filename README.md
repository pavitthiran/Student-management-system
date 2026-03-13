# Student Management System

A production-ready full-stack web application for managing student records, built with **Spring Boot** (backend) and **HTML/CSS/JavaScript** (frontend). The system implements **Role-Based Access Control (RBAC)** with **JWT authentication** and features a professional architecture with DTOs, validation, pagination, and comprehensive error handling.

---

## Screenshots

### Login Page
![Login Page](screenshots/Login-page/Screenshot%202026-03-12%20190952.png)

The login page allows users to authenticate with their email and password.

---

### Register Page
![Register Page](screenshots/Register-page/Screenshot%202026-03-12%20191014.png)

New users can register for an account by providing their email and password.

---

### Admin Dashboard
![Admin Dashboard](screenshots/Admin-dashboard/Screenshot%202026-03-12%20191050.png)

The admin dashboard displays all students in a paginated table.

---

### Student Dashboard
![Student Dashboard](screenshots/Student-dashboard/Screenshot%202026-03-12%20191143.png)

Students can view and update their personal information.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Features](#features)
3. [Technology Stack](#technology-stack)
4. [Project Structure](#project-structure)
5. [Database Schema](#database-schema)
6. [API Endpoints](#api-endpoints)
7. [Security Implementation](#security-implementation)
8. [Configuration](#configuration)
9. [Installation & Running](#installation--running)
10. [Testing](#testing)
11. [Key Features Explained](#key-features-explained)
12. [Troubleshooting](#troubleshooting)
13. [License](#license)

---

## Project Overview

This Student Management System provides a comprehensive solution for educational institutions to manage student data. It separates concerns between administrators and students, ensuring proper access control and data privacy.

### Key Design Principles

- **Email as Identity**: Email serves as the primary identifier, connecting user accounts with student profiles
- **RESTful Architecture**: Clean API design with proper HTTP methods and status codes
- **Security First**: JWT-based authentication with BCrypt password encryption
- **Separation of Concerns**: DTOs, Services, Controllers, and Repositories properly layered
- **User Experience**: Clean frontend with form validation and automatic logout on session expiry

---

## Features

### Authentication & Authorization

- **JWT-based Authentication**: Secure token-based authentication with 24-hour expiration
- **Role-Based Access Control (RBAC)**:
  - **ADMIN**: Full CRUD operations on all student records
  - **STUDENT**: View and update only their own profile
- **BCrypt Password Encryption**: Industry-standard password hashing
- **Automatic Session Management**: Auto-logout on token expiration

### Admin Features

- **Dashboard**: View all students with pagination support
- **Add Student**: Create new student records with auto-generated student IDs
- **Edit Student**: Update existing student information
- **Delete Student**: Remove student records from the database
- **Search & Filter**: Paginated student list for better performance

### Student Features

- **Self-Registration**: Register using email and password
- **Profile Linking**: Automatic connection to admin-created profiles via email
- **Self-Profile Creation**: Create profile if not already created by admin
- **Profile Update**: Update personal details (name, course, phone)
- **Privacy**: Cannot access other students' profiles

### Technical Features

- **DTO Pattern**: Data Transfer Objects for clean API contracts
- **Input Validation**: Server-side validation with meaningful error messages
- **Global Exception Handling**: Consistent error responses across all endpoints
- **Logging**: Comprehensive logging for debugging and monitoring
- **Pagination**: Efficient data loading for large datasets

---

## Technology Stack

### Backend

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17+ | Programming language |
| Spring Boot | 3.2.0 | Application framework |
| Spring Data JPA | - | Database access |
| Hibernate | 6.3.1 | ORM framework |
| MySQL | 8.x | Relational database |
| Spring Security | 6.2.0 | Security framework |
| JWT | - | Token-based authentication |
| Lombok | - | Boilerplate code reduction |
| Validation | - | Input validation |

### Frontend

| Technology | Purpose |
|------------|---------|
| HTML5 | Markup language |
| CSS3 | Styling and responsive design |
| JavaScript (ES6+) | Client-side logic |
| Fetch API | HTTP requests |

---

## Project Structure

```
Student Management System/
├── backend/
│   ├── pom.xml                 # Maven configuration
│   ├── mvnw.cmd               # Maven wrapper
│   └── src/main/
│       ├── java/com/studentmanagement/
│       │   ├── StudentManagementApplication.java  # Main application
│       │   ├── DataInitializer.java               # Default data setup
│       │   ├── config/
│       │   │   └── SecurityConfig.java            # Security configuration
│       │   ├── controller/
│       │   │   ├── AuthController.java           # Authentication endpoints
│       │   │   ├── StudentController.java        # Student CRUD endpoints
│       │   │   └── InitController.java          # Initialization endpoint
│       │   ├── dto/
│       │   │   ├── StudentRequestDTO.java        # Request validation
│       │   │   └── StudentResponseDTO.java      # Response formatting
│       │   ├── entity/
│       │   │   ├── Student.java                  # Student entity
│       │   │   ├── User.java                     # User entity
│       │   │   └── Role.java                     # Role enum
│       │   ├── exception/
│       │   │   ├── ApiErrorResponse.java         # Error response structure
│       │   │   ├── GlobalExceptionHandler.java   # Centralized error handling
│       │   │   └── ResourceNotFoundException.java # Custom exception
│       │   ├── filter/
│       │   │   └── JwtAuthenticationFilter.java   # JWT request filter
│       │   ├── repository/
│       │   │   ├── StudentRepository.java        # Student data access
│       │   │   └── UserRepository.java           # User data access
│       │   ├── service/
│       │   │   └── StudentService.java           # Business logic
│       │   └── util/
│       │       └── JwtUtil.java                  # JWT utilities
│       └── resources/
│           └── application.properties            # App configuration
└── frontend/
    ├── index.html           # Main HTML file
    ├── styles.css          # CSS styling
    └── app.js              # JavaScript logic
```

---

## Database Schema

### Users Table

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| email | VARCHAR(255) | UNIQUE, NOT NULL | User's email (used as username) |
| password | VARCHAR(255) | NOT NULL | BCrypt encrypted password |
| role | VARCHAR(20) | NOT NULL | ADMIN or STUDENT |
| student_id | VARCHAR(20) | NULL | Linked student's ID |

### Students Table

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| student_id | VARCHAR(20) | UNIQUE, NOT NULL | Auto-generated ID (STU001, STU002...) |
| email | VARCHAR(255) | UNIQUE, NOT NULL | Student's email |
| name | VARCHAR(255) | NOT NULL | Student's full name |
| course | VARCHAR(255) | - | Course name |
| phone_number | VARCHAR(20) | - | Contact number |

### Relationship

```
users.student_id → students.student_id
     ↓
  Foreign Key (nullable)
```

---

## API Endpoints

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/auth/login` | User login | Public |
| POST | `/api/auth/register` | User registration | Public |
| POST | `/api/init` | Initialize default data | Public |

### Admin Endpoints (Admin Only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/students?page=0&size=10` | List all students (paginated) |
| GET | `/api/admin/students/{id}` | Get student by ID |
| POST | `/api/admin/students/add` | Create new student |
| PUT | `/api/admin/students/update/{id}` | Update student |
| DELETE | `/api/admin/students/delete/{id}` | Delete student |

### Student Endpoints (Student Only)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/student/profile` | Get own profile |
| POST | `/api/update` | Create/update own profile |

---

## Security Implementation

### Authentication Flow

1. **Login**: User submits email/password → Server validates → Returns JWT token
2. **Token Storage**: Frontend stores token in localStorage
3. **Subsequent Requests**: Token included in Authorization header

### JWT Configuration

- **Token Expiration**: 24 hours (86400000 milliseconds)
- **Algorithm**: HS256
- **Secret Key**: Configurable in application.properties

### Password Security

- **Encryption**: BCrypt with strength 10
- **No Plain Storage**: Passwords are never stored in plain text

### Authorization Rules

| Endpoint | ADMIN | STUDENT |
|----------|-------|---------|
| GET /api/admin/students | ✓ | ✗ |
| POST /api/admin/students | ✓ | ✗ |
| PUT /api/admin/students/* | ✓ | ✗ |
| DELETE /api/admin/students/* | ✓ | ✗ |
| GET /api/student/profile | ✓ | ✓ |
| POST /api/update | ✓ | ✓ |

---

## Configuration

### Application Properties

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/student_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# JWT Configuration
jwt.secret=MySecretKeyForJWTTokenGenerationAndValidation12345678901234567890
jwt.expiration=86400000
```

### Database Setup

1. Install MySQL Server 8.x
2. Create database:
   ```sql
   CREATE DATABASE student_management;
   ```
3. Update credentials in application.properties

---

## Installation & Running

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL Server 8.x
- Web browser (Chrome, Firefox, Edge)

### Backend Setup

```bash
# Navigate to backend directory
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The backend will start at `http://localhost:8080`

### Initialize Default Data

```bash
# Create default admin user
curl -X POST http://localhost:8080/api/init
```

**Default Admin Credentials:**
- Email: `pavitthiranrock@gmail.com`
- Password: `pavitthiran`

### Frontend Setup

1. Navigate to the `frontend` directory
2. Open `index.html` in a web browser
3. Or use a local server (recommended):
   ```bash
   # Using Python
   python -m http.server 8000
   
   # Using Node.js
   npx serve
   ```
4. Access at `http://localhost:8000`

---

## Testing

### Using Postman/cURL

#### 1. Initialize
```bash
curl -X POST http://localhost:8080/api/init
```

#### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"pavitthiranrock@gmail.com","password":"pavitthiran"}'
```

#### 3. Use Token
Copy the token from response and use in subsequent requests:
```bash
curl -X GET http://localhost:8080/api/admin/students \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Test Credentials

| Email | Password | Role |
|-------|----------|------|
| pavitthiranrock@gmail.com | pavitthiran | ADMIN |

---

## Key Features Explained

### Email-Based Identity System

The system uses email as the primary identity, enabling automatic profile linking:

1. **Admin creates student** → Stores email in students table
2. **Student registers** → System checks if email exists in students table
3. **Email exists** → Links user account to existing student profile
4. **Email doesn't exist** → Allows student to create new profile

### Student ID Generation

- IDs are auto-generated in format: STU001, STU002, STU003...
- Frontend never sends student_id - backend handles generation
- Sequential numbering ensures uniqueness

### Profile Update Logic

When a student updates their profile:

1. Backend retrieves user by email from JWT token
2. Searches for student by email in students table
3. **If found** → Updates existing record
4. **If not found** → Creates new record with auto-generated student_id
5. Links student_id to user account

### Session Management

- JWT tokens expire after 24 hours
- Frontend checks for 401 responses automatically
- On 401: Clears localStorage, shows "Session expired" message, redirects to login

---

## System Architecture

The application follows a **layered architecture**:

```
┌─────────────────────────────────────────────┐
│           Frontend (HTML/CSS/JS)            │
│   - User Interface                          │
│   - API Calls via Fetch                     │
└─────────────────────┬───────────────────────┘
                      │ HTTP Requests/Responses
┌─────────────────────▼───────────────────────┐
│         REST API (Spring Boot)              │
│   - Controllers handle endpoints            │
│   - Authentication & Authorization           │
└─────────────────────┬───────────────────────┘
                      │ Business Logic
┌─────────────────────▼───────────────────────┐
│        Service Layer (Java)                │
│   - Business logic processing              │
│   - Data validation                        │
└─────────────────────┬───────────────────────┘
                      │ Data Access
┌─────────────────────▼───────────────────────┐
│     Repository Layer (Spring Data JPA)      │
│   - Database queries                       │
│   - Entity mapping                         │
└─────────────────────┬───────────────────────┘
                      │ JDBC
┌─────────────────────▼───────────────────────┐
│            MySQL Database                   │
│   - Users table                            │
│   - Students table                         │
└─────────────────────────────────────────────┘
```

**Layer Communication:**
1. **Frontend** → Sends HTTP requests to REST API endpoints
2. **Controller** → Receives requests, validates input, calls service
3. **Service** → Contains business logic, performs operations
4. **Repository** → Interfaces with database using JPA/Hibernate
5. **Database** → Stores and retrieves data

---

## Skills Demonstrated

- Spring Boot REST API development
- JWT Authentication & Token-based security
- Role-Based Access Control (RBAC)
- MySQL database design & management
- DTO pattern for clean API responses
- Global Exception Handling
- Input Validation with Spring Validation
- Pagination using Spring Data JPA
- Frontend–Backend integration using Fetch API
- BCrypt password encryption
- Spring Security configuration
- Logging and debugging

---

## Future Improvements

- Docker containerization for easy deployment
- Unit and integration testing with JUnit
- Redis caching for improved performance
- Admin analytics dashboard
- Email verification for student registration
- File upload support for student documents
- Password reset functionality
- Two-factor authentication (2FA)
- REST API documentation with Swagger/OpenAPI
- Mobile-responsive design improvements

---

## Example API Response

### Login Response
```json
{
  "email": "pavitthiranrock@gmail.com",
  "role": "ADMIN",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJwdXZpdHRocmFucm9jay5nbWFpbC5jb20iLCJyb2xlIjoiQURNSU4iLCJpYXQiOjE3MDY3NjQ4MDB9..."
}
```

### Get All Students Response
```json
{
  "content": [
    {
      "id": 1,
      "studentId": "STU001",
      "name": "Pavithiran",
      "email": "pavitthiranrock@gmail.com",
      "course": "Computer Science",
      "phoneNumber": "1234567890"
    }
  ],
  "totalPages": 1,
  "totalElements": 1,
  "size": 10,
  "number": 0
}
```

---

## Troubleshooting

### Common Issues

#### 1. Database Connection Error
```
Cannot connect to database
```
**Solution**: Check MySQL is running and credentials in application.properties are correct

#### 2. Port Already in Use
```
Port 8080 is already in use
```
**Solution**: Change port in application.properties or stop other application using port 8080

#### 3. JWT Token Expired
```
401 Unauthorized
```
**Solution**: Login again to get new token (automatic on frontend)

#### 4. CORS Error
```
Access-Control-Allow-Origin
```
**Solution**: Already configured in SecurityConfig.java - ensure frontend calls correct API URL

#### 5. Duplicate Email Error
```
Duplicate entry for key 'email'
```
**Solution**: Email must be unique - use a different email address

### Logs Location

- Backend logs: Console output
- Enable SQL logging: Set `spring.jpa.show-sql=true` in application.properties

---

## License

This project is for educational purposes and is provided as-is.

---

## Author

Built with Spring Boot and modern web technologies. Feel free to use and modify for learning purposes.
