package tasks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TaskManagerTest {
    TaskManager manager;

    @BeforeEach
    void setUp() {
        manager = new TaskManager(new InMemoryTaskRepository());


    }

    @Test
    void markAsDoneThrowTaskNotFoundException() {
        Task task1 = new Task("test1");
        manager.addTask(task1);

        assertThrows(TaskNotFoundException.class, () -> manager.markAsDone(task1.getId() + 1));

        manager.markAsDone(task1.getId());
        assertTrue(task1.isDone());

    }

    @Test
    void deleteTaskThrowsTaskNotFoundException() {
        assertThrows(TaskNotFoundException.class, () -> manager.deleteTask(-1));

    }

    @Test
    void findOverdueTasksReturnOnlyOverdueTasks() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.parse("2026-12-08"));
        Task task2 = new Task("test2", Priority.LOW, LocalDate.parse("2026-12-10"));
        Task task3 = new Task("test3", Priority.LOW, LocalDate.parse("2026-12-12"));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.parse("2026-12-06"));

        manager.addTask(task1);
        manager.addTask(task2);
        manager.addTask(task3);
        manager.addTask(task4);

        assertEquals(List.of(task1, task4), manager.findOverdueTasks());
    }


}
