# TaskFlow — Microservices-Based Task Management System

A backend application built with Java and Spring Boot, demonstrating REST API development, authentication, independent services, database integration and resilience patterns.

## 1. Project Overview

TaskFlow is a task-management backend that is being extended towards a microservices architecture.

The project contains two independent Spring Boot applications:

- **TaskFlow:** Main application responsible for task-management functionality.
- **User Service:** Independent application responsible for user-related operations.

The services communicate through REST APIs and maintain separate database ownership.

## 2. Architecture

```mermaid
flowchart TB
    Client["Client / Postman"]

    subgraph TASKFLOW["TaskFlow — Main Application"]
        Security["Spring Security + JWT"]
        API["REST Controllers"]
        Service["Service Layer"]
        CB["Resilience4j Circuit Breaker"]
        Repo["Task Repositories"]
    end

    subgraph USER["User Service"]
        UC["User Controller"]
        US["User Service"]
        UR["User Repository"]
    end

    DB1[("TaskFlow MySQL")]
    DB2[("User Service MySQL")]

    Client --> Security
    Security --> API
    API --> Service
    Service --> Repo
    Repo --> DB1
    Service --> CB
    CB -->|"REST / HTTP"| UC
    UC --> US
    US --> UR
    UR --> DB2
```

## 3. Technology Stack

| Area | Technologies |
|---|---|
| Language | Java |
| Framework | Spring Boot |
| Security | Spring Security, JWT |
| API | REST |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| Resilience | Resilience4j |
| Build | Maven |
| Testing | JUnit 5, Mockito |
| Containerization | Docker |
| Version control | Git, GitHub |

## 4. Repository Structure

```text
taskflow-api/
│
├── src/
│   ├── main/
│   └── test/
│
├── user-service/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   └── pom.xml
│
├── Dockerfile
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 5. User Service

User Service is an independent Spring Boot application.

**Port:** 8081

**Database:** `user_service_db`

### Available endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Retrieve all users |
| GET | `/api/users/{id}` | Retrieve user by ID |
| GET | `/api/users/email/{email}` | Retrieve user by email |

### Sample request

```json
{
  "fullName": "Rahul Sharma",
  "email": "rahul.sharma@example.com"
}
```

## 6. Resilience and Failure Handling

Resilience4j is used to protect the downstream User Service communication.

The implementation demonstrates:

- Circuit breaker pattern.
- Failure handling and fallback behaviour.
- Circuit breaker states: CLOSED, OPEN and HALF_OPEN.
- Monitoring through Spring Boot Actuator.

The objective is to prevent repeated failures in a downstream dependency from unnecessarily affecting the calling application.

## 7. Local Setup

### Prerequisites

- Java 17
- Maven
- MySQL
- Git
- Eclipse IDE or another Java IDE

### Database configuration

Create the required MySQL databases before starting the applications.

Configure database credentials through environment variables rather than committing passwords to Git.

User Service uses:

```properties
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Configure the corresponding database properties for the main TaskFlow application using its existing application configuration.

### Start TaskFlow

From the repository root:

```bash
mvnw.cmd spring-boot:run
```

### Start User Service

Open a separate terminal:

```bash
cd user-service
mvnw.cmd spring-boot:run
```

User Service runs on port 8081.

Make sure MySQL is running and the required environment variables are available to both applications.

## 8. Testing

Run the Maven test suite for each application:

```bash
mvnw.cmd clean verify
```

For User Service, execute the same command from its directory:

```bash
cd user-service
mvnw.cmd clean verify
```

Use Postman to test REST endpoints and verify successful and failure scenarios.

## 9. Development Goals

The project is being developed incrementally to demonstrate:

- Independent service boundaries.
- REST-based service communication.
- Authentication and authorization.
- Resilience and fault handling.
- Automated testing.
- Maintainable application architecture.

Future learning milestones include event-driven communication using Apache Kafka, database performance optimization, cloud deployment and infrastructure as code.

## 10. Security Notes

- Never commit database passwords or JWT secrets.
- Use environment variables for sensitive configuration.
- Keep test credentials separate from production credentials.
- Review `.gitignore` before committing configuration changes.

---

**Project:** TaskFlow API  
**Repository:** https://github.com/PrajjavalSrivastava/taskflow-api  
**Maintainer:** Prajjaval Srivastava
