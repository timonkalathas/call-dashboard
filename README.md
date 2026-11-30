# Call Dashboard REST API

A lightweight, layered RESTful API built with **Java 21** and **Spring Boot** for managing call records and agent notes. Chosen for strong static typing, clean dependency injection, and fast HTTP boundary testing with MockMvc.

## Features Implemented

- **Active Call Listing (`GET /calls`):** Retrieves all non-archived calls with consistent response DTO shaping.
- **Call Detail Lookup (`GET /calls/{callId}`):** Returns full call details including an always-present `notes` array.
- **Call Archiving (`PATCH /calls/{callId}/archive`):** Marks a call as archived (`is_archived: true`), excluding it from active listings.
- **Agent Notes (`POST /calls/{callId}/notes`):** Adds ID-tagged notes to existing calls with boundary payload validation.
- **Centralized Error Handling (`@RestControllerAdvice`):** Standardizes all 400, 404, 405, and 500 responses into a uniform `{"error": "..."}` JSON contract.
- **Automated Integration Tests & CI:** 10 MockMvc integration tests executed automatically on every push and pull request via GitHub Actions.

---

## Architecture Overview

The application follows a layered backend architecture:

1. **Models (`Call`, `Note`):** Pure domain entities representing call records and agent notes.
2. **DTOs (`CallResponse`, `CallDetailResponse`, `NoteRequest`, `NoteResponse`):** Java records controlling exact JSON serialization contracts per endpoint.
3. **Repository (`CallRepository`):** In-memory data access layer initialized with seed data, isolating storage concerns from business rules.
4. **Service (`CallService`):** Business logic layer handling active call filtering, call archiving, and unique note ID generation.
5. **Controller & Exception Handling (`CallController`, `ApiExceptionHandler`):** HTTP boundary layer managing REST endpoints, input validation (`400 Bad Request`), and centralized error responses (`404 Not Found`).

---

## Getting Started

### Prerequisites
- Java 21+
- Maven Wrapper (`./mvnw` included)

### Run the Application
```bash
./mvnw spring-boot:run
```
The server starts on `http://localhost:8081` (configured in `src/main/resources/application.properties`).

### Run Automated Tests
```bash
./mvnw test
```

---

## API Endpoints

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/calls` | Retrieve all non-archived calls | `200 OK` |
| `GET` | `/calls/{callId}` | Retrieve a single call with its notes | `200 OK`, `404 Not Found` |
| `PATCH` | `/calls/{callId}/archive` | Archive a call (`is_archived: true`) | `200 OK`, `404 Not Found` |
| `POST` | `/calls/{callId}/notes` | Add a note to a specific call | `201 Created`, `400 Bad Request`, `404 Not Found` |

### Example Requests (`curl`)

- **List active calls:**
  ```bash
  curl -s http://localhost:8081/calls
  ```
- **Get a single call:**
  ```bash
  curl -s http://localhost:8081/calls/1
  ```
- **Add a note to a call:**
  ```bash
  curl -s -X POST http://localhost:8081/calls/1/notes \
    -H "Content-Type: application/json" \
    -d '{"content": "Customer requested pricing details"}'
  ```
- **Archive a call:**
  ```bash
  curl -s -X PATCH http://localhost:8081/calls/1/archive
  ```

### Standard Error Response Format

All error responses return a consistent JSON object:
```json
{
  "error": "Call not found"
}
```

---

## Known Limitations

- **In-Memory Storage:** Data is stored in memory and resets whenever the application restarts (no persistent database attached yet).
- **Concurrency:** The underlying `ArrayList` store is not thread-safe under high concurrent write loads.
- **No Authentication:** Endpoints are currently unauthenticated for local development and demo purposes.

---

## CI/CD

Every push to `main` and every pull request triggers the **GitHub Actions** workflow (`.github/workflows/ci.yml`), which sets up JDK 21 and executes the full MockMvc test suite (`./mvnw -B test`).