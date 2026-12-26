package tasks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class TaskServiceTest {

    @Autowired
    TaskRepository repository;

    TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository);


    }

    @Test
    void markAsDoneThrowTaskNotFoundException() {
        Task task1 = new Task("test1");
        Task saved1 = service.addTask(task1);

        assertThrows(TaskNotFoundException.class, () -> service.markAsDone(saved1.getId() + 1));

    }

    @Test
    void markAsDoneChangeStatus() {
        Task task1 = new Task("test1");
        Task saved1 = service.addTask(task1);

        service.markAsDone(saved1.getId());
        assertTrue(saved1.isDone());
    }

    @Test
    void deleteTaskThrowsTaskNotFoundException() {
        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(-1));

    }

    @Test
    void getTasksSortedByPrioritySort() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.now().plusDays(5));
        Task task2 = new Task("test2", Priority.HIGH, LocalDate.now().plusMonths(1));
        Task task3 = new Task("test3", Priority.MEDIUM, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = service.addTask(task1);
        Task saved2 = service.addTask(task2);
        Task saved3 = service.addTask(task3);
        Task saved4 = service.addTask(task4);

        assertEquals(List.of(saved2, saved3, saved1, saved4), service.getTasksSortedByPriority());
    }

    @Test
    void getTaskContainingFindTasks() {
        Task task1 = new Task("testTask 1", Priority.LOW, LocalDate.now().plusDays(5));
        Task saved1 = service.addTask(task1);

        assertEquals(List.of(saved1), service.getTasksContaining("TEST"));

    }

    @Test
    void getStatisticsReturnsCorrectData() {
        Task task1 = new Task("test1", Priority.LOW, LocalDate.now().plusDays(5));
        Task task2 = new Task("test2", Priority.HIGH, LocalDate.now().plusMonths(1));
        Task task3 = new Task("test3", Priority.MEDIUM, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = service.addTask(task1);
        Task saved2 = service.addTask(task2);
        Task saved3 = service.addTask(task3);
        Task saved4 = service.addTask(task4);

        service.markAsDone(saved1.getId());

        assertEquals(new TaskStatistics(4,1, Map.of(Priority.LOW, 2L, Priority.MEDIUM, 1L, Priority.HIGH, 1L))
                , service.getStatistics());
    }

    @Test
    void getStatisticsReturnsZeroes() {
        assertEquals(new TaskStatistics(0,0,Map.of()), service.getStatistics());
    }

    @Test
    void getOverdueTasksReturnsOverdueTasks() {
        Task task1 = new Task("no due date", Priority.LOW, null);
        Task task2 = new Task("done", Priority.HIGH, LocalDate.now().minusDays(1));
        task2.markAsDone();
        Task task3 = new Task("test3", Priority.MEDIUM, LocalDate.now().minusDays(2));
        Task task4 = new Task("test4", Priority.LOW, LocalDate.now().minusWeeks(3));

        Task saved1 = service.addTask(task1);
        Task saved2 = service.addTask(task2);
        Task saved3 = service.addTask(task3);
        Task saved4 = service.addTask(task4);

        service.addTask(new Task("future", Priority.LOW, LocalDate.now().plusDays(5)));

        assertEquals(List.of(saved3, saved4), service.getOverdueTasks());

    }




}
