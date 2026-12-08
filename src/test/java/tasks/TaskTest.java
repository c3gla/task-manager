package tasks;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void constructorThrowsWhenDescriptionIsBlank() {

        assertThrows(IllegalArgumentException.class, () -> new Task(""));
        assertThrows(IllegalArgumentException.class, () -> new Task(" "));
    }

    @Test
    void newTaskHaveStatusFalseAndPriorityLOW() {

        Task task = new Task("test");

        assertFalse(task.isDone());
        assertEquals(Priority.LOW, task.getPriority());
    }

    @Test
    void afterMarkAsDoneIsDoneReturnTrue() {

        Task task = new Task("test");
        task.markAsDone();
        assertTrue(task.isDone());
    }

    @Test
    void twoRestoreTaskWithSameIdAreEqualAndWithDifferentAreNot() {

        Task task1 = Task.restore(10, "test2", true, Priority.HIGH, null);
        Task task2 = Task.restore(10, "test", true, Priority.HIGH, null);
        Task task3 = Task.restore(11, "test", true, Priority.HIGH, null);

        assertEquals(task1, task2);
        assertNotEquals(task1, task3);

    }

    @Test
    void getDueDateReturnEmptyOptionalWhenNullAndDateWhenNot() {

        Task task1 = Task.restore(10, "test2", true, Priority.HIGH, null);
        Task task2 = Task.restore(11, "test2", true, Priority.HIGH, LocalDate.parse("2006-12-12"));

        assertEquals(Optional.empty(), task1.getDueDate());
        assertEquals(Optional.of(LocalDate.parse("2006-12-12")), task2.getDueDate());

    }

    @Test
    void newTaskHasGreaterId() {
        Task task1 = Task.restore(100, "test2", true, Priority.HIGH, null);
        Task task2 = new Task("test");

        assertTrue(task2.getId() > 100);
    }
}