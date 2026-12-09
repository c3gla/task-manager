package tasks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTaskRepositoryTest {

    private TaskRepository repository;

    @BeforeEach
    void create() {
        repository = new InMemoryTaskRepository();
    }

    @Test
    void addedTaskInFindAllAndFindByIdReturnIt() {
        Task task = new Task("Test");

        repository.add(task);
        assertTrue(repository.findAll().contains(task));
        assertEquals(task, repository.findById(1).get());

    }

    @Test
    void findByIdReturnOptionalEmptyWhenEmpty() {
        assertEquals(Optional.empty(), repository.findById(2));
    }

    @Test
    void deleteByIdDeleteTaskOrReturnFalse() {
        Task task = new Task("Test");
        repository.add(task);

        assertTrue(repository.deleteById(1));
        assertFalse(repository.findAll().contains(task));

        assertFalse(repository.deleteById(3));
    }

    @Test
    void changingReturnListDoNotChangeRepositoryContents() {
        Task task = new Task("Test");
        repository.add(task);

        List<Task> tasks = repository.findAll();
        tasks.clear();

        assertFalse(repository.findAll().isEmpty());

    }

    @Test
    void findAllReturnOnlyMatchingTasks() {
        Task task1 = new Task("test1");
        Task task2 = new Task("test2");

        repository.add(task1);
        repository.add(task2);

        assertEquals(List.of(task2), repository.findAll(task -> task.getId() > 1));
        assertEquals(List.of(task1, task2), repository.findAll(task -> task.getId() > 0));

    }



}
