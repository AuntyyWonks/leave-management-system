# Vacation Leave Management System

A Spring Boot REST API for managing employee vacation leave requests, featuring JWT authentication, role-based authorization, and comprehensive vacation day tracking.


## Overview

This application provides a complete solution for managing vacation leave requests in an organization. Employees can submit requests, track remaining days, and cancel pending requests. Managers can approve or reject requests and monitor overlapping leave periods. The system includes JWT-based authentication and comprehensive role-based access control.

## Features

### Core Features
- **JWT Authentication** with BCrypt password hashing
- **Role-Based Authorization** (EMPLOYEE & MANAGER roles)
- **Leave Request Management** - create, view, cancel, approve, reject
- **Vacation Day Tracking** with automatic balance calculation
- **Overlapping Request Detection** for managers
- **Business Day Calculation** excluding weekends
- **Input Validation** with comprehensive error handling

### Employee Features
- Register new accounts and secure login
- Submit leave requests with date validation
- Cancel pending requests
- View personal leave history with status filtering
- Check remaining vacation days balance

### Manager Features
- View all employee leave requests
- Approve or reject requests with comments
- Filter requests by status (PENDING, APPROVED, REJECTED, CANCELLED)
- View requests for specific employees
- Detect overlapping leave requests across date ranges
- Full audit trail of all leave decisions

## Technology Stack

- **Framework**: Spring Boot 3.x
- **Security**: Spring Security with JWT tokens
- **Database**: H2 (in-memory for development/testing)
- **ORM**: Spring Data JPA with Hibernate
- **Validation**: Bean Validation (JSR-303)
- **Build Tool**: Maven
- **Java Version**: Java 21+

### Key Dependencies
- **Spring Boot**: 3.5.4
- **Java**: 21
- **JWT**: 0.12.3 (jjwt-api, jjwt-impl, jjwt-jackson)
- **Lombok**: 1.18.38
- **H2 Database**: Runtime scope
- **Spring Boot Starters**:
  - spring-boot-starter-web
  - spring-boot-starter-security
  - spring-boot-starter-data-jpa
  - spring-boot-starter-validation
  - spring-boot-starter-actuator
  - spring-boot-starter-test

## Architecture

### Project Structure
```
```
src/main/java/com/Impact/vacationLeaveManagement/
├── controller/           # REST controllers (AuthController, EmployeeController, ManagerController)
├── dto/                  # Data Transfer Objects (Request/Response DTOs)
├── entity/               # JPA entities (Employee, LeaveRequest)
├── mapper/              # Entity-DTO mappers (LeaveRequestMapper)
├── repository/          # Data access layer (Spring Data JPA repositories)
├── security/            # Security configuration (JWT, UserDetails, Filters)
├── service/             # Business logic (EmployeeService, LeaveRequestService)
└── config/              # Application configuration
```
```
### Design Patterns
- **Repository Pattern**: Data access abstraction
- **DTO Pattern**: Data transfer objects for API communication
- **Builder Pattern**: Entity and DTO construction
- **Service Layer Pattern**: Business logic separation
- **Mapper Pattern**: Entity-DTO conversion

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **IDE** with Lombok support (IntelliJ IDEA, Eclipse with Lombok plugin)

## Installation

```bash
# Clone the repository
git clone git clone http://impact-awbdbp@git.codesubmit.io/impact/time-off-requester-fivhgw
cd vacation-leave-management

# Clean and compile
mvn clean compile

# Run the application
mvn spring-boot:run
```

**Application URLs:**
- API Base URL: `http://localhost:8080/api`
- H2 Console: `http://localhost:8080/h2-console`
- Health Check: `http://localhost:8080/actuator/health`

## Configuration

### application.properties

```properties
# ==============================
# Test Database Configuration
# ==============================
spring.profiles.active=test
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver

# ==============================
# JPA / Hibernate
# ==============================
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# ==============================
# H2 Console
# ==============================
spring.h2.console.enabled=true

# ==============================
# JWT Configuration
# ==============================
jwt.secret=an-at-least-256-bits
jwt.expiration=86400000

# ==============================
# Actuator
# ==============================
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always

# ==============================
# Logging Configuration
# ==============================
logging.level.com.Impact.vacationLeaveManagement=DEBUG
logging.level.org.springframework.security=WARN
```

### Environment Variables

For production deployment, use environment variables:

```bash
JWT_SECRET=your-production-secret-key
JWT_EXPIRATION=86400000
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/vacation_db
SPRING_DATASOURCE_USERNAME=your_username
SPRING_DATASOURCE_PASSWORD=your_password
```

## API Documentation

### Authentication Flow

1. **Register**: `POST /api/auth/register` - Create new employee account
2. **Login**: `POST /api/auth/login` - Authenticate and receive JWT token
3. **Use Token**: Include `Authorization: Bearer <token>` header in all protected requests

### Valid Enum Values

**LeaveStatus**: `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`  
**Roles**: `EMPLOYEE`, `MANAGER`

## API Endpoints Summary

| Role     | Method | Endpoint | Description | Auth Required |
|----------|--------|----------|-------------|---------------|
| Public   | POST   | `/api/auth/register` | Register a new employee | N |
| Public   | POST   | `/api/auth/login` | Login and get JWT token | N |
| Employee | GET    | `/api/employee/my-leave-requests?status={status}` | View personal leave requests (optional status filter) | Y |
| Employee | POST   | `/api/employee/request-leave` | Submit a new leave request | Y |
| Employee | POST   | `/api/employee/cancel-leave/{requestId}` | Cancel a pending leave request | Y |
| Employee | GET    | `/api/employee/remaining-days` | Get remaining vacation days | Y |
| Manager  | GET    | `/api/manager/requests?status={status}` | View all leave requests (optional status filter) | Y |
| Manager  | PUT | `/api/manager/requests/{leaveId}/process` | Approve or reject a leave request | Y |
| Manager  | GET | `/api/manager/requests/employee/{employeeId}` | View requests of a specific employee | Y |
| Manager  | GET | `/api/manager/requests/overlapping?vacationStartDate={date}&vacationEndDate={date}` | Check for overlapping leave requests   |  |

**Notes:**
- `{leaveId}` = Leave request ID (Long)
- `{employeeId}` = Employee ID (String)
- `{requestId}` = Leave request ID (Long)
- `{status}` = LeaveStatus enum (PENDING, APPROVED, REJECTED, CANCELLED)
- All protected endpoints require `Authorization: Bearer <token>` header
- Employee endpoints are accessible by both EMPLOYEE and MANAGER roles
- Manager endpoints require MANAGER role specifically

## Request/Response Examples

### Authentication

#### Register Employee
```http
POST /api/auth/register
Content-Type: application/json

{
  "emplId": "EMP003",
  "firstName": "Emily",
  "lastName": "Simpson",
  "password": "password123",
  "role": "EMPLOYEE"
}
```

**Response (Success):**
```json
{
  "message": "Employee registered successfully",
  "employeeId": "EMP003"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "emplId": "EMP003",
  "password": "password123"
}
```

**Response (Success):**
```json
{
  "message": "Login successful",
  "employeeId": "EMP003",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "roles": "EMPLOYEE"
}
```

### Employee Operations

#### Request Leave
```http
POST /api/employee/request-leave
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "vacation_start_date": "2025-09-15",
  "vacation_end_date": "2025-09-20",
  "reason": "Family vacation"
}
```

**Response (Success):**
```json
{
  "leaveId": 1,
  "employee": "EMP003",
  "fullName": "Emily Simpson",
  "status": "PENDING",
  "reason": "Family vacation",
  "resolved_by": null,
  "request_created_at": "2025-08-25T10:30:00Z",
  "vacation_start_date": "2025-09-15",
  "vacation_end_date": "2025-09-20",
  "resolution_comment": null,
  "resolved_at": null,
  "days_requested": 5,
  "days_remaining": 24
}
```

#### Cancel Leave
```http
DELETE /api/employee/cancel-leave/1
Authorization: Bearer <JWT>
```
**Response**
```json
{
  "message": "Leave request successfully cancelled",
  "leaveId": 1,
  "status": "CANCELLED"
}
```

#### Get Remaining Days
```http
GET /api/employee/remaining-days
Authorization: Bearer <JWT>
```

**Response:**
```json
{
  "remainingDays": 24
}
```

### Manager Operations

#### Process Leave Request
```http
PUT /api/manager/requests/1/process
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "status": "APPROVED",
  "managerComments": "Approved for the requested dates"
}
```

**Response (Success):**
```json
{
  "leaveId": 1,
  "employee": "EMP003",
  "fullName": "Emily Simpson",
  "status": "APPROVED",
  "resolved_by": "MGR001",
  "request_created_at": "2024-08-25T10:30:00Z",
  "vacation_start_date": "2025-09-15",
  "vacation_end_date": "2025-09-20",
  "reason": "Family vacation",
  "resolution_comment": "Approved for the requested dates",
  "resolved_at": "2025-08-25T14:45:00Z",
  "days_requested": 6,
  "days_remaining": 24
}
```

## Database Schema

### Employees Table
```sql
CREATE TABLE employees (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  empl_id VARCHAR(255) UNIQUE NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(255) NOT NULL,
  vacation_days_remaining INTEGER DEFAULT 30 NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP,
  CONSTRAINT uk_employee_empl_id UNIQUE (empl_id)
);
```

### Leave Requests Table
```sql
CREATE TABLE leave_requests (
  leave_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_name VARCHAR(255) NOT NULL,
  employee_id BIGINT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  days_requested INTEGER NOT NULL,
  reason VARCHAR(500),
  status VARCHAR(255),
  resolved_by VARCHAR(255),
  resolution_comment VARCHAR(500),
  request_date TIMESTAMP NOT NULL,
  processed_date TIMESTAMP,
  vacation_days_remaining INTEGER NOT NULL,
  FOREIGN KEY (employee_id) REFERENCES employees(id)
);
```

## Security

### Authentication & Authorization
- **JWT Tokens**: HMAC-SHA256 signed, 24-hour expiration (configurable)
- **Password Encryption**: BCrypt with salt
- **Role-Based Access Control**: Method-level security with @PreAuthorize
- **Stateless Sessions**: No server-side session storage

### Security Features
- CSRF protection disabled (stateless JWT)
- CORS enabled for cross-origin requests
- H2 console access (development only)
- Method-level security annotations
- Custom JWT authentication filter
- Comprehensive input validation

### Protected Resources
- **Employee endpoints**: Accessible by EMPLOYEE and MANAGER roles
- **Manager endpoints**: Restricted to MANAGER role only
- **Public endpoints**: Authentication and H2 console (development)

## Default Data

The application can be seeded with default users for testing:

| Employee ID | Password    | Role     | Name         | Default Vacation Days |
|-------------|-------------|----------|--------------|-----------------------|
| MGR001      | manager123  | MANAGER  | Manager User | 30                    |
| EMP001      | employee123 | EMPLOYEE | Employee User| 30                    |

## Testing

### Running Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ClassName
```

### Test Configuration
- **In-memory H2 database** for test isolation
- **Security auto-configuration** disabled in test profiles
- **MockMvc** for integration testing
- **JUnit 5** and Spring Boot Test framework

### Test Categories
- **Unit Tests**: Service layer business logic
- **Integration Tests**: Controller endpoints with security
- **Repository Tests**: Data access layer
- **Security Tests**: JWT authentication and authorization

## Troubleshooting

### Common Issues

**JWT Token Expired**: Tokens expire after 24 hours. Re-login to get a new token.

**Access Denied**: Ensure you have the correct role for the endpoint and valid JWT token.

**H2 Console Access**: For development, access H2 console at `http://localhost:8080/h2-console` with:
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (empty)

**Database Connection**: Check that H2 is properly configured in application.properties.

---

**Version**: 0.0.1-SNAPSHOT  
**Spring Boot**: 3.5.4  
**Java**: 21
