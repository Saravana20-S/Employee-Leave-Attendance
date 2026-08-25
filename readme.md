# Employee Leave Attendance Management System

A Spring Boot backend application for managing **employees, departments, leave requests, and employee attendance**, with **Google OAuth2 / OpenID Connect (OIDC)** authentication.

The application follows a layered architecture using REST APIs, Spring Data JPA, Hibernate, PostgreSQL, DTOs, validation, centralized exception handling, and Spring Security.

---

## 📌 Project Overview

The Employee Leave Attendance Management System provides APIs to:

- Manage departments
- Manage employees
- Search employees
- Paginate and sort employees
- Find employees by department
- Manage employee leave requests
- Approve leave requests
- Reject leave requests
- Cancel leave requests
- Manage employee attendance
- Validate request data
- Handle exceptions globally
- Authenticate employees using Google OAuth2 / OpenID Connect

The application follows this authentication model:

```text
Employee is created in the database first
                ↓
Employee email is registered
                ↓
Employee logs in using Google
                ↓
Google authenticates the user
                ↓
Spring Security receives OIDC user
                ↓
Google email is matched with Employee.email
                ↓
Employee is allowed to continue
```

A Google account is **not automatically converted into an employee**.

---

# 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access |
| Hibernate | ORM / JPA implementation |
| PostgreSQL | Relational database |
| Lombok | Reduces boilerplate code |
| Jakarta Validation | Request validation |
| Spring Security | Authentication and authorization |
| OAuth2 Client | Google OAuth2 login |
| OpenID Connect | Google identity authentication |
| Maven | Dependency management and build |
| IntelliJ IDEA | Development environment |
| Postman | API testing |
| Git / GitHub | Version control |

---

# 🏗️ Application Architecture

The project follows a layered architecture:

```text
Client / Postman / Browser
            ↓
       Controller
            ↓
         Service
            ↓
       Repository
            ↓
       JPA / Hibernate
            ↓
       PostgreSQL
```

Security is handled through Spring Security:

```text
Browser
   ↓
Google OAuth2
   ↓
OpenID Connect
   ↓
Spring Security
   ↓
OidcUser
   ↓
EmployeeRepository
   ↓
Employee
```

---

# 📁 Project Structure

```text
employee-leave-attendance/
│
├── .mvn/
│
├── src/
│   ├── main/
│   │   │
│   │   ├── java/
│   │   │   └── org/
│   │   │       └── bridgelabz/
│   │   │           └── employeeleaveattendance/
│   │   │               │
│   │   │               ├── config/
│   │   │               │   └── SecurityConfig.java
│   │   │               │
│   │   │               ├── controller/
│   │   │               │   ├── AttendanceController.java
│   │   │               │   ├── DepartmentController.java
│   │   │               │   ├── EmployeeController.java
│   │   │               │   └── LeaveController.java
│   │   │               │
│   │   │               ├── dto/
│   │   │               │   ├── request/
│   │   │               │   └── response/
│   │   │               │
│   │   │               ├── exception/
│   │   │               │   ├── AttendanceNotFoundException.java
│   │   │               │   ├── DepartmentNotFoundException.java
│   │   │               │   ├── EmployeeNotFoundException.java
│   │   │               │   ├── LeaveNotFoundException.java
│   │   │               │   ├── ErrorResponse.java
│   │   │               │   └── GlobalExceptionHandler.java
│   │   │               │
│   │   │               ├── model/
│   │   │               │   ├── Attendance.java
│   │   │               │   ├── AttendanceStatus.java
│   │   │               │   ├── Department.java
│   │   │               │   ├── Employee.java
│   │   │               │   ├── EmployeeStatus.java
│   │   │               │   ├── LeaveRequest.java
│   │   │               │   ├── LeaveStatus.java
│   │   │               │   ├── LeaveType.java
│   │   │               │   └── Role.java
│   │   │               │
│   │   │               ├── repositories/
│   │   │               │   ├── AttendanceRepository.java
│   │   │               │   ├── DepartmentRepository.java
│   │   │               │   ├── EmployeeRepository.java
│   │   │               │   └── LeaveRepository.java
│   │   │               │
│   │   │               ├── service/
│   │   │               │   ├── AttendanceService.java
│   │   │               │   ├── DepartmentService.java
│   │   │               │   ├── EmployeeService.java
│   │   │               │   └── LeaveService.java
│   │   │               │
│   │   │               └── EmployeeLeaveAttendanceApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

# 🗄️ Database

The application uses **PostgreSQL**.

Database:

```text
employee_leave_db
```

Main tables:

```text
department
employee
leave_request
attendance
```

## Database Relationships

```text
Department
    │
    │ 1
    │
    └──────────< Employee
                    │
                    ├──────────< LeaveRequest
                    │
                    └──────────< Attendance
```

The `LeaveRequest` entity also contains an `approvedBy` relationship to `Employee`.

---

# 👨‍💼 Employee Management

Base URL:

```text
/api/employees
```

## Create Employee

```http
POST /api/employees
```

Example request:

```json
{
  "name": "Anand Haraijan",
  "email": "anandharijan009@gmail.com",
  "phone": "9876543210",
  "departmentId": 1,
  "role": "EMPLOYEE"
}
```

New employees are automatically assigned:

```text
status = ACTIVE
```

---

## Get Employee by ID

```http
GET /api/employees/{id}
```

Example:

```http
GET /api/employees/1
```

---

## Get All Employees

Employee listing supports pagination and sorting.

```http
GET /api/employees?page=0&size=10&sort=name,asc
```

---

## Search Employees

```http
GET /api/employees/search?name=Anand&page=0&size=10
```

The employee name search is case-insensitive.

---

## Update Employee

```http
PUT /api/employees/{id}
```

Example:

```json
{
  "name": "Anand Updated",
  "email": "anandharijan009@gmail.com",
  "phone": "9876543211",
  "departmentId": 1,
  "role": "HR"
}
```

---

## Delete Employee

```http
DELETE /api/employees/{id}
```

---

# 🏢 Department Management

Base URL:

```text
/api/departments
```

## Create Department

```http
POST /api/departments
```

Example:

```json
{
  "name": "Engineering",
  "description": "Software Development Department"
}
```

---

## Get Department by ID

```http
GET /api/departments/{id}
```

---

## Get All Departments

```http
GET /api/departments
```

Departments are intentionally returned as a simple list because the application does not require pagination for departments.

---

## Get Employees by Department

```http
GET /api/departments/{departmentId}/employees
```

Example:

```http
GET /api/departments/1/employees
```

This returns employees belonging to the selected department.

---

## Delete Department

```http
DELETE /api/departments/{id}
```

---

# 📝 Leave Management

Base URL:

```text
/api/leaves
```

## Leave Types

```text
CASUAL
SICK
EARNED
UNPAID
```

## Leave Statuses

```text
PENDING
APPROVED
REJECTED
CANCELLED
```

---

## Create Leave Request

```http
POST /api/leaves/employee/{employeeId}
```

Example:

```http
POST /api/leaves/employee/1
```

Request body:

```json
{
  "leaveType": "CASUAL",
  "startDate": "2026-08-25",
  "endDate": "2026-08-27",
  "reason": "Personal work"
}
```

New leave requests start with:

```text
PENDING
```

---

## Get Leave by ID

```http
GET /api/leaves/{id}
```

---

## Get Employee Leaves

```http
GET /api/leaves/employee/{employeeId}
```

---

## Get Leaves by Status

```http
GET /api/leaves/status/{status}
```

Example:

```http
GET /api/leaves/status/PENDING
```

---

## Approve Leave

```http
PUT /api/leaves/{leaveId}/approve/{approverId}
```

Example:

```http
PUT /api/leaves/1/approve/2
```

Only pending leave requests can be approved.

---

## Reject Leave

```http
PUT /api/leaves/{leaveId}/reject/{approverId}
```

Only pending leave requests can be rejected.

---

## Cancel Leave

```http
PUT /api/leaves/{leaveId}/cancel
```

Only pending leave requests can be cancelled.

---

# 🕐 Attendance Management

Base URL:

```text
/api/attendance
```

## Attendance Status

```text
PRESENT
ABSENT
HALF_DAY
```

---

## Mark Attendance

```http
POST /api/attendance
```

Example:

```json
{
  "employeeId": 1,
  "attendanceDate": "2026-08-23",
  "status": "PRESENT"
}
```

Only one attendance record is allowed for an employee on a particular date.

The application uses both service-level checking and a database uniqueness constraint for employee/date.

---

## Get Attendance by ID

```http
GET /api/attendance/{id}
```

---

## Get Employee Attendance

```http
GET /api/attendance/employee/{employeeId}
```

---

## Get Attendance by Date

```http
GET /api/attendance/date/{date}
```

Example:

```http
GET /api/attendance/date/2026-08-23
```

---

## Get Attendance Between Dates

```http
GET /api/attendance/between?startDate=2026-08-01&endDate=2026-08-31
```

---

# 🔐 Security

The application uses:

```text
Spring Security
       +
OAuth2 Client
       +
OpenID Connect
       +
Google
```

Google authentication uses these scopes:

```text
openid
profile
email
```

---

# 🔑 Google OAuth2 / OIDC Configuration

The application uses environment variables for sensitive Google credentials.

`application.properties`:

```properties
spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
spring.security.oauth2.client.registration.google.scope=openid,profile,email
```

The real Google Client Secret should never be committed to GitHub.

---

## Google Redirect URI

For local development:

```text
http://localhost:8080/login/oauth2/code/google
```

This redirect URI must be configured in the Google OAuth client.

---

## Google Login URL

Start Google login using:

```text
http://localhost:8080/oauth2/authorization/google
```

---

# 🔄 Google OIDC Authentication Flow

```text
User
 ↓
Application
 ↓
/oauth2/authorization/google
 ↓
Spring Security
 ↓
Google
 ↓
User Login
 ↓
Google Authorization
 ↓
Authorization Code
 ↓
Spring Security
 ↓
OpenID Connect
 ↓
OidcUser
 ↓
EmployeeRepository
 ↓
Employee.email
 ↓
Authentication completed
```

---

# 👤 OidcUser

After successful Google authentication, Spring Security provides an `OidcUser`.

The application can access information such as:

```java
oidcUser.getSubject();
oidcUser.getEmail();
oidcUser.getFullName();
```

Example:

```text
Google User ID: 103639801843224817377
Google Email: user@gmail.com
Google Name: User Name
```

---

# 🔗 Google User → Employee

The application does not automatically create an employee after Google login.

The employee must already exist in the database.

The authentication process is:

```text
Google Account
      ↓
Google Email
      ↓
OidcUser.getEmail()
      ↓
EmployeeRepository.findByEmail()
      ↓
Employee
```

Example:

```text
Employee.email
        =
Google account email
```

If the employee exists:

```text
Google Authentication
        ↓
Employee Found
        ↓
Continue Login
```

If the employee does not exist:

```text
Google Authentication
        ↓
Employee Not Found
        ↓
Reject Login
```

This prevents any random Google account from automatically becoming an employee.

---

# 🛡️ Employee Roles

The application contains three roles:

```text
EMPLOYEE
HR
ADMIN
```

These roles are stored in the `Employee` entity.

The next security layer can use these roles for endpoint-level authorization.

---

# ⚠️ Exception Handling

The application uses centralized exception handling through:

```java
@RestControllerAdvice
```

Custom exceptions include:

```text
EmployeeNotFoundException
DepartmentNotFoundException
LeaveNotFoundException
AttendanceNotFoundException
```

Supporting classes:

```text
ErrorResponse
GlobalExceptionHandler
```

---

## Exception Flow

```text
Controller
    ↓
Service
    ↓
Exception
    ↓
GlobalExceptionHandler
    ↓
ErrorResponse
    ↓
JSON Response
```

Example response:

```json
{
  "timestamp": "2026-08-23T20:30:00",
  "status": 404,
  "error": "EMPLOYEE_NOT_FOUND",
  "message": "Employee with ID 10 not found",
  "path": "/api/employees/10"
}
```

---

# ⚙️ PostgreSQL Configuration

Example configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/employee_leave_db
spring.datasource.username=YOUR_DATABASE_USERNAME
spring.datasource.password=YOUR_DATABASE_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Use your own PostgreSQL credentials.

Do not commit database passwords or OAuth secrets to GitHub.

---

# ▶️ Running the Application

## 1. Clone the Repository

```bash
git clone <your-github-repository-url>
cd employee-leave-attendance
```

---

## 2. Create PostgreSQL Database

Create:

```text
employee_leave_db
```

---

## 3. Configure Environment Variables

Windows PowerShell:

```powershell
$env:GOOGLE_CLIENT_ID="your-google-client-id"
$env:GOOGLE_CLIENT_SECRET="your-google-client-secret"
```

Configure your PostgreSQL credentials through your local configuration or environment variables.

---

## 4. Run the Application

Using Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or run:

```text
EmployeeLeaveAttendanceApplication
```

from IntelliJ IDEA.

Application runs on:

```text
http://localhost:8080
```

---

# 🧪 API Testing

The REST APIs were tested using Postman.

Recommended testing sequence:

```text
1. Create Department
        ↓
2. Get Department
        ↓
3. Create Employee
        ↓
4. Get Employee
        ↓
5. Get All Employees
        ↓
6. Search Employee
        ↓
7. Get Employees by Department
        ↓
8. Create Leave
        ↓
9. Get Leave
        ↓
10. Approve / Reject / Cancel Leave
        ↓
11. Mark Attendance
        ↓
12. Get Attendance
```

Google OAuth2/OIDC login should be tested through a browser because OAuth2 authentication uses browser redirects.

---

# 🌿 Git Branching Strategy

The project uses two main branches:

```text
main
│
└── Initial empty branch


dev
│
├── Project Base + Entities
├── Repositories
├── Request + Response DTOs
├── Employee + Department
├── Leave Management
├── Attendance Management
├── Global Exception Handling
└── Google OAuth2 / OIDC Security
```

Development work is maintained on:

```text
dev
```

The `main` branch is maintained as the clean base branch for the project workflow.

---

# 📝 Commit Convention

All commits follow:

```text
[Ariyan Pujari] feature message
```

Example commit history:

```text
[Ariyan Pujari] create project base and entities
[Ariyan Pujari] add repositories
[Ariyan Pujari] add request and response DTOs
[Ariyan Pujari] add employee and department features
[Ariyan Pujari] add leave management feature
[Ariyan Pujari] add attendance management feature
[Ariyan Pujari] add global exception handling
[Ariyan Pujari] add Google OAuth2 OIDC security
```

---

# 📊 Project Features

| Feature | Status |
|---|---|
| Spring Boot Setup | ✅ Completed |
| PostgreSQL | ✅ Completed |
| JPA / Hibernate | ✅ Completed |
| Department Management | ✅ Completed |
| Employee Management | ✅ Completed |
| Employee Search | ✅ Completed |
| Employee Pagination | ✅ Completed |
| Employee Sorting | ✅ Completed |
| Department Employee Filtering | ✅ Completed |
| Leave Management | ✅ Completed |
| Leave Approval | ✅ Completed |
| Leave Rejection | ✅ Completed |
| Leave Cancellation | ✅ Completed |
| Attendance Management | ✅ Completed |
| Duplicate Attendance Protection | ✅ Completed |
| DTO Validation | ✅ Completed |
| Custom Exceptions | ✅ Completed |
| Global Exception Handler | ✅ Completed |
| Spring Security | ✅ Completed |
| Google OAuth2 | ✅ Completed |
| OpenID Connect | ✅ Completed |
| Google → Employee Email Verification | ✅ Completed |
| AOP Logging | ⏭️ Skipped |
| JWT | ⏭️ Not Added |
| Full Role Authorization | 🚧 Next Security Layer |
| Frontend | 🚧 Future |
| Production Deployment | 🚧 Future |

---

# 🚧 Current Security Status

The current implementation has:

```text
Google OAuth2
      ↓
OpenID Connect
      ↓
OidcUser
      ↓
Google Email
      ↓
EmployeeRepository
      ↓
Employee Verification
```

The next security improvement is to use the employee's role:

```text
EMPLOYEE
HR
ADMIN
```

for authorization.

For example:

```text
EMPLOYEE
   ↓
Employee APIs

HR
   ↓
HR APIs

ADMIN
   ↓
Administrative APIs
```

---

# 🔮 Future Improvements

Possible future improvements include:

1. Implement complete role-based authorization.
2. Protect APIs based on `EMPLOYEE`, `HR`, and `ADMIN`.
3. Add automated unit tests.
4. Add integration tests.
5. Add audit logging.
6. Add API documentation using Swagger/OpenAPI.
7. Add frontend using React or Angular.
8. Add production environment configuration.
9. Add reporting and attendance summaries.
10. Add leave and attendance dashboards.
11. Add production deployment.
12. Improve authentication failure handling.
13. Add more detailed authorization rules.

---

# 🚫 Intentionally Skipped

The following features were intentionally not added at the current stage:

```text
AOP
JWT Authentication
Advanced Leave Overlap Detection
Frontend
Production Deployment
```

They can be added later if required.

---

# 👨‍💻 Author

## Ariyan Pujari

Employee Leave Attendance Management System built using:

```text
Java 21
Spring Boot
Spring Web
Spring Data JPA
Hibernate
PostgreSQL
Lombok
Jakarta Validation
Spring Security
OAuth2
OpenID Connect
Maven
Git
GitHub
Postman
```

---

# ⭐ Project Summary

The Employee Leave Attendance Management System demonstrates a complete Spring Boot backend workflow:

```text
PostgreSQL
    ↓
JPA / Hibernate
    ↓
Repositories
    ↓
Services
    ↓
DTOs
    ↓
Validation
    ↓
REST Controllers
    ↓
Global Exception Handling
    ↓
Spring Security
    ↓
Google OAuth2
    ↓
OpenID Connect
    ↓
Employee Authentication
```

The project is designed to be extended with role-based authorization, testing, frontend integration, and production deployment.