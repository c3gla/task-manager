package tasks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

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
        Task saved1 = manager.addTask(task1);

        assertThrows(TaskNotFoundException.class, () -> manager.markAsDone(saved1.getId() + 1));

    }

    @Test
    void markAsDoneChangeStatus() {
        Task task1 = new Task("test1");
        Task saved1 = manager.addTask(task1);

        manager.markAsDone(saved1.getId());
        assertTrue(saved1.isDone());
    }

    @Test
    void deleteTaskThrowsTaskNotFoundException() {
        assertThrows(TaskNotFoundException.class, () -> manager.deleteTask(-1));

    }

    @Test
    void findOverdueTasksReturnsOnlyOverdueTasks() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.now().plusDays(5));
        Task task2 = new Task("test2", Priority.LOW, LocalDate.now().plusMonths(1));
        Task task3 = new Task("test3", Priority.LOW, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = manager.addTask(task1);
        Task saved2 = manager.addTask(task2);
        Task saved3 = manager.addTask(task3);
        Task saved4 = manager.addTask(task4);

        assertEquals(List.of(saved3, saved4), manager.getOverdueTasks());
    }

    @Test
    void getTasksSortedByPrioritySort() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.now().plusDays(5));
        Task task2 = new Task("test2", Priority.HIGH, LocalDate.now().plusMonths(1));
        Task task3 = new Task("test3", Priority.MEDIUM, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = manager.addTask(task1);
        Task saved2 = manager.addTask(task2);
        Task saved3 = manager.addTask(task3);
        Task saved4 = manager.addTask(task4);

        assertEquals(List.of(saved2, saved3, saved1, saved4), manager.getTasksSortedByPriority());
    }

    @Test
    void getTaskContainingFindTasks() {
        Task task1 = new Task("testTask 1", Priority.LOW, LocalDate.now().plusDays(5));
        Task saved1 = manager.addTask(task1);

        assertEquals(List.of(saved1), manager.getTasksContaining("TEST"));

    }

    @Test
    void getStatisticsReturnsCorrectData() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.now().plusDays(5));
        Task task2 = new Task("test2", Priority.HIGH, LocalDate.now().plusMonths(1));
        Task task3 = new Task("test3", Priority.MEDIUM, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = manager.addTask(task1);
        Task saved2 = manager.addTask(task2);
        Task saved3 = manager.addTask(task3);
        Task saved4 = manager.addTask(task4);

        manager.markAsDone(saved1.getId());

        assertEquals(new TaskStatistics(4,1, Map.of(Priority.LOW, 2L, Priority.MEDIUM, 1L, Priority.HIGH, 1L))
                , manager.getStatistics());
    }

    @Test
    void getStatisticsReturnsZeroes() {
        assertEquals(new TaskStatistics(0,0,Map.of()), manager.getStatistics());
    }

    @Test
    void getOverdueTasksReturnsOverdueTasks() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.now().plusDays(5));
        Task task2 = new Task("test2", Priority.HIGH, LocalDate.now().plusMonths(1));
        Task task3 = new Task("test3", Priority.MEDIUM, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = manager.addTask(task1);
        Task saved2 = manager.addTask(task2);
        Task saved3 = manager.addTask(task3);
        Task saved4 = manager.addTask(task4);

        assertEquals(List.of(saved3, saved4), manager.getOverdueTasks());

    }


}
