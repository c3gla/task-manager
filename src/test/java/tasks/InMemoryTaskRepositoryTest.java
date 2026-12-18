package tasks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTaskRepositoryTest {

    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
    }

    @Test
    void addedTaskInFindAllAndFindByIdReturns() {
        Task task = new Task("Test");

        Task saved = repository.add(task);
        assertTrue(repository.findAll().contains(saved));
        assertEquals(saved, repository.findById(saved.getId()).get());

    }

    @Test
    void findByIdReturnOptionalEmptyWhenEmpty() {
        assertEquals(Optional.empty(), repository.findById(2));
    }

    @Test
    void deleteByIdDeleteTaskOrReturnFalse() {
        Task task = new Task("Test");
        Task saved = repository.add(task);

        assertTrue(repository.deleteById(saved.getId()));
        assertFalse(repository.findAll().contains(saved));

    }

    @Test
    void deleteByIdReturnFalse() {
        assertFalse(repository.deleteById(-1));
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
        Task task1 = new Task("test1", Priority.LOW);
        Task task2 = new Task("test2", Priority.HIGH);

        Task saved1 = repository.add(task1);
        Task saved2 = repository.add(task2);

        assertEquals(List.of(saved1), repository.findAll(task -> task.getPriority() == task1.getPriority()));
        assertEquals(List.of(saved1, saved2), repository.findAll(task -> task.getPriority().ordinal() >= task1.getPriority().ordinal()));

    }



}
