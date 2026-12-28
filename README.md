# Task Manager

A REST API for managing tasks, written in Java with Spring Boot. Data is stored in an H2 database file.

## Features
- Adding tasks (max 200 characters) with a priority and an optional due date (not from the past)
- Deleting tasks and marking them as done
- Filtering and sorting by priority, listing overdue tasks
- Searching by description (case-insensitive)
- Statistics: total, completed and per priority

## Tech Stack
Java 25, Spring Boot 4 (Web MVC, Spring Data JPA), H2, Maven, JUnit

## Getting Started
Requirements: JDK 25 or newer, Maven.

Run the application (it starts on port 8080):

```bash
mvn spring-boot:run
```

Run the tests:

```bash
mvn test
```

The database file is created in the `data/` directory on first start.

## Endpoints

Base URL: `http://localhost:8080`. Requests and responses use JSON.

| Method | Path | Description | Success |
| :--- | :--- | :--- | :--- |
| `GET` | `/tasks` | List all tasks | `200` |
| `GET` | `/tasks?priority=HIGH` | List tasks with the given priority (`LOW`, `MEDIUM`, `HIGH`) | `200` |
| `GET` | `/tasks?sort=priority` | List all tasks, highest priority first | `200` |
| `GET` | `/tasks/{id}` | Get a task by id | `200` |
| `GET` | `/tasks/overdue` | List unfinished tasks with a due date in the past | `200` |
| `GET` | `/tasks/search?text=buy` | List tasks whose description contains the text | `200` |
| `GET` | `/tasks/statistics` | Get task statistics | `200` |
| `POST` | `/tasks` | Create a task | `201` |
| `PATCH` | `/tasks/{id}/done` | Mark a task as done | `200` |
| `DELETE` | `/tasks/{id}` | Delete a task | `204` |

If both `priority` and `sort` are given, only the filter is applied. Unknown `sort` values are ignored.

### Example: creating a task

```bash
curl -i -X POST http://localhost:8080/tasks -H "Content-Type: application/json" -d '{"description":"Buy milk","priority":"HIGH","dueDate":"2028-12-30"}'
```

`description` is required. `priority` defaults to `LOW`, and `dueDate` (`yyyy-MM-dd`) is optional.

The response has status `201 Created` and a `Location: /tasks/1` header:

```json
{
  "id": 1,
  "description": "Buy milk",
  "done": false,
  "priority": "HIGH",
  "dueDate": "2028-12-30"
}
```

## Errors

Errors use the `ProblemDetail` format:

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "Task with id: 999 not found."
}
```

| Code | Meaning |
| :--- | :--- |
| `400` | Invalid input, e.g. an empty description, an unknown priority or a wrong date format |
| `404` | The task does not exist |
| `500` | Unknown error |

## Project Structure
- `TaskController` – maps HTTP requests to service calls
- `GlobalExceptionHandler` – maps exceptions to HTTP error responses
- `TaskService` – application logic
- `TaskRepository` – data access
- `Task`, `Priority`, `TaskStatistics` – model
- `CreateTaskRequest`, `TaskResponse` – request and response bodies

## Known Limitations
- No authentication: anyone who can reach the API can change all tasks
- Only the done status of an existing task can be changed
- Some `400` responses have a generic message, e.g. for an unknown priority in the request body

## History
The project started as a console application. That version is marked with the `v1-console` tag.
The project current of the program is `v2-rest-api`.

## Roadmap
- PostgreSQL and Docker
- Authentication with Spring Security
