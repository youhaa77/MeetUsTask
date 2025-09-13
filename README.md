# MeetUsTask - Spring Boot Task Management API

A simple Spring Boot application for:

- User registration and login with JWT
- Task CRUD operations (for authenticated users)
- In-memory H2 database
- Global exception handling

---

## Requirements

- Java 17+
- Maven 3.8+
- Postman or curl (for testing)

---

## Setup & Run

1. **Clone the repo**

```bash
git clone <>
cd MeetUsTask
Build the project

bash
Copy code
mvn clean install
Run the app

bash
Copy code
mvn spring-boot:run
App runs at: http://localhost:8080

API Endpoints
Authentication
POST /auth/register

json
Copy code
{
  "email": "user@example.com",
  "password": "mypassword",
  "name": "youhanna"
}
POST /auth/login

json
Copy code
{
  "email": "user@example.com",
  "password": "mypassword"
}
Response: JWT token

POST /auth/logout → Invalidates JWT token

Tasks (JWT required in Authorization: Bearer <token>)
POST /tasks/{userId} → Create a task

GET /tasks/{userId} → Get all tasks for a user

PUT /tasks/{taskId} → Update a task

DELETE /tasks/{taskId} → Delete a task

H2 Database Console
URL: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:testdb

User: sa

Password: 

Running Tests
In IDE: Right-click test class or src/test/java → Run

With Maven:

bash
Copy code
mvn test
Covers success and failure cases for UserService, AuthService, and TaskService.

Notes
Passwords are stored hashed with BCrypt

JWT tokens are required for task operations

Tokens can be invalidated on logout using in-memory blacklist