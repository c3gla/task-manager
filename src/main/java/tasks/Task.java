package tasks;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class Task {

    private static int nextId = 1;
    private final int id;
    private final String description;
    private boolean statusIsDone = false;
    private final Priority priority;
    private final LocalDate dueDate;


    public Task(String description) {
        this(description, Priority.LOW, null);
    }

    public Task(String description, Priority priority) {
        this(description, priority, null);
    }

    public Task(String description, Priority priority, LocalDate dueDate) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Zadanie nie może nie mieć treści.");
        }

        this.description = description;
        id = nextId;
        this.priority = Objects.requireNonNull(priority, "Priorytet nie może być null");
        this.dueDate = dueDate;
        nextId++;
    }

    private Task(int id, String description, boolean done, Priority priority,LocalDate dueDate) {
        this.id = id;
        this.description = description;
        this.statusIsDone = done;
        this.priority = Objects.requireNonNull(priority, "Priorytet nie może być null");
        this.dueDate = dueDate;
        nextId = Math.max(nextId, id + 1);

    }

    public static Task restore(int id, String description, boolean done, Priority priority, LocalDate dueDate) {
        return new Task(id, description, done, priority, dueDate);
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDone() {
        return statusIsDone;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<LocalDate> getDueDate() {
        return Optional.ofNullable(dueDate);
    }


    public void markAsDone() {
        statusIsDone = true;
    }

    @Override
    public String toString() {

        String status = statusIsDone ? "Wykonane" : "Do zrobienia";
        String deadline = getDueDate()
                .map(LocalDate::toString)
                .orElse("brak");

        return String.format("Zadanie %d: %s. Status: %s. Ważność: %s. Termin: %s",
                id, description, status, priority, deadline);

    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id == task.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

