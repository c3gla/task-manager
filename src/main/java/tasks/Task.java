package tasks;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name="tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String description;

    private boolean done = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    private LocalDate dueDate;

    @Column(nullable = false)
    private Instant createdAt;


    protected Task() {}

    public Task(String description) {
        this(description, Priority.LOW, null);
    }

    public Task(String description, Priority priority) {
        this(description, priority, null);
    }

    public Task(String description, Priority priority, LocalDate dueDate) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("The description cannot be empty.");
        }

        this.description = description;
        id = null;
        this.priority = Objects.requireNonNull(priority, "The priority cannot be empty.");
        this.dueDate = dueDate;
        createdAt = Instant.now();
    }

    private Task(int id, String description, boolean done, Priority priority,LocalDate dueDate) {
        this.id = id;
        this.description = description;
        this.done = done;
        this.priority = Objects.requireNonNull(priority, "The priority cannot be empty.");
        this.dueDate = dueDate;


    }

    public static Task restore(int id, String description, boolean done, Priority priority, LocalDate dueDate) {
        return new Task(id, description, done, priority, dueDate);
    }

    public Integer getId() {
        return id;
    }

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

    public Instant getCreatedAt() {return createdAt;}


    public void markAsDone() {
        done = true;
    }

    @Override
    public String toString() {

        String status = done ? "Done" : "To do";
        String deadline = getDueDate()
                .map(LocalDate::toString)
                .orElse("Null");

        return String.format("Task %d: %s. Status: %s. Priority: %s. Deadline: %s",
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

