package tasks;

import java.time.LocalDate;

public record TaskResponse(int id, String description, boolean done, Priority priority, LocalDate dueDate) {

    public static TaskResponse from(Task task){
        return new TaskResponse(task.getId(), task.getDescription(), task.isDone(), task.getPriority(), task.getDueDate().orElse(null));
    }
}
