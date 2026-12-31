package tasks;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(int id, String description, boolean done, Priority priority, LocalDate dueDate, Instant createdAt) {

    public static TaskResponse from(Task task){
        return new TaskResponse(task.getId(), task.getDescription(), task.isDone(), task.getPriority(), task.getDueDate().orElse(null), task.getCreatedAt());
    }
}
