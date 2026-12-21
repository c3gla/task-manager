package tasks;

import java.time.LocalDate;

public record CreateTaskRequest(String description, Priority priority, LocalDate dueDate) {
    }

