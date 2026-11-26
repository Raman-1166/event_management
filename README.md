# Event Management API

A REST API for creating events, registering for them and managing approvals. Built with Spring Boot, with JWT authentication and role-based access.

## Features
- Register and log in with JWT tokens
- Create, update, list and delete events
- Register for an event or cancel a registration; full events are rejected
- Admin endpoints to approve or reject events, list users and change user roles
- Request validation, a global exception handler and consistent API responses
- Swagger UI for the API docs

## Tech Stack
- Java 17, Spring Boot
- Spring Security with JWT
- Spring Data JPA
- H2 in-memory database (data resets on every restart)
- springdoc OpenAPI (Swagger UI)
- Maven

## API Overview

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Events | `GET /api/events`, `GET /api/events/{id}`, `POST /api/events`, `PUT /api/events/{id}`, `DELETE /api/events/{id}` |
| Registrations | `POST /api/registrations/events/{eventId}/register`, `DELETE /api/registrations/events/{eventId}/cancel`, `GET /api/registrations/my`, `GET /api/registrations/events/{eventId}` |
| Admin | `GET /api/admin/events`, `PUT /api/admin/events/{id}/approve`, `PUT /api/admin/events/{id}/reject`, `GET /api/admin/users`, `PUT /api/admin/users/{id}/role` |

## Run Locally
```bash
git clone https://github.com/Raman-1166/event_management.git
cd event_management
mvn spring-boot:run
```
The API runs at `http://localhost:8080`. Open `http://localhost:8080/swagger-ui.html` to try the endpoints.

## Project Structure
```text
src/main/java/com/eventmanager/
├── config/       # Security, OpenAPI, sample data
├── controller/   # REST controllers
├── dto/          # Request and response objects
├── entity/       # JPA entities
├── enums/        # Role, event and registration status
├── exception/    # Custom exceptions and global handler
├── repository/   # Data access layer
├── security/     # JWT filter and token provider
└── service/      # Business logic
```

## Author
Raman Chourasiya. [GitHub](https://github.com/Raman-1166)
