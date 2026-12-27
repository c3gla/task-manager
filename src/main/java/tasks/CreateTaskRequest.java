package tasks;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateTaskRequest(
        @NotBlank(message = "description is required.")
        @Size(max = 200, message = "Description can have at most 200 characters.")
        String description,
        Priority priority,
        @FutureOrPresent(message = "Due date cannot be a date in the past.")
        LocalDate dueDate) {
    }

