# Task Manager

A task management application written in Java (Maven).

- **Base URL:** `http://localhost:8080/`
- **Format:** JSON (`application/json`)
- **Versioning:** `v1`

## Features
- Adding tasks with a priority and an optional due date
- Deleting tasks and marking them as done
- Sorting and filtering by priority, listing overdue tasks
- Statistics and searching by description
- Saving and reading tasks from an H2 database file

## Getting Started
1. Requirements: JDK 26.0.1, Maven.
    - In IntelliJ: open the project and run the `TaskManagerApplication` class
    - Tests: `mvn test`

2. Send a sample request:

```bash
curl -i -X POST http://localhost:8080/tasks -H "Content-Type: application/json" -d '{"description":"Buy milk","priority":"HIGH","dueDate":"2026-12-30"}'

curl http://localhost:8080/tasks
```

## Endpoints

| Method | Path | Description | Auth |
| :--- | :--- | :--- | :--- |
| `GET` | `/tasks?priority=HIGH&sort=priority` | List of all tasks (optional filtering by priority and/or sorting by priority) | No |
| `GET` | `/tasks/overdue` | List of overdue tasks | No |
| `GET` | `/tasks/{id}` | Get a specific task by ID | No |
| `GET` | `/tasks/search?text=Buy` | List of tasks containing the specified text in the description | No |
| `GET` | `/tasks/statistics` | Task statistics | No |
| `POST` | `/tasks` | Create a new task | No |
| `DELETE` | `/tasks/{id}` | Delete a task | No |
| `PATCH` | `/tasks/{id}/done` | Mark a task as done | No |

### Example Response (`201 Created`)

```json
{
  "id": 3,
  "description": "test",
  "done": true,
  "priority": "LOW",
  "dueDate": null
}
```

## Error Codes

| Code | Meaning | What to do |
| :--- | :--- | :--- |
| `400` | Invalid input data | Check the fields and types in the payload |
| `404` | Not found | Check the resource `id` |

## Roadmap
- Input validation and error handling
- Authorization
