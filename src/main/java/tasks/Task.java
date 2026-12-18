package tasks;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class Task {

    private Integer id;
    private final String description;
    private boolean done = false;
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
        id = null;
        this.priority = Objects.requireNonNull(priority, "Priorytet nie może być null");
        this.dueDate = dueDate;
    }

    private Task(int id, String description, boolean done, Priority priority,LocalDate dueDate) {
        this.id = id;
        this.description = description;
        this.done = done;
        this.priority = Objects.requireNonNull(priority, "Priorytet nie może być null");
        this.dueDate = dueDate;


    }

    public static Task restore(int id, String description, boolean done, Priority priority, LocalDate dueDate) {
        return new Task(id, description, done, priority, dueDate);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {this.id = id;}

    public String getDescription() {
        return description;
    }

    public boolean isDone() {
        return done;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<LocalDate> getDueDate() {
        return Optional.ofNullable(dueDate);
    }


    public void markAsDone() {
        done = true;
    }

    @Override
    public String toString() {

        String status = done ? "Wykonane" : "Do zrobienia";
        String deadline = getDueDate()
                .map(LocalDate::toString)
                .orElse("brak");

        return String.format("Zadanie %d: %s. Status: %s. Ważność: %s. Termin: %s",
                id, description, status, priority, deadline);

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        if(id == null || task.id == null) return false;
        return id.equals(task.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

