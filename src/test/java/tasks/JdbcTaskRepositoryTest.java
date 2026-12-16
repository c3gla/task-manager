package tasks;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class JdbcTaskRepositoryTest {

    public JdbcTaskRepository repository;

    @BeforeEach
    void setUp() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:./data/tasks" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        repository = new JdbcTaskRepository(dataSource);
        repository.createTableIfNotExists();
    }

    @Test
    void emptyBaseReturnEmptyList() {
        //repository.add(new Task("Opis", Priority.HIGH, null));
        assertEquals(List.of(), repository.findAll());
    }

    @Test
    void addedTaskReturnInFindAll() {
        Task task = new Task("Opis", Priority.HIGH, null);
        repository.add(task);
        Task task2 = Task.restore(task.getId(), task.getDescription(), task.isDone(), task.getPriority(), task.getDueDate().orElse(null));

        assertEquals(List.of(task), repository.findAll());
        assertEquals(task.getDescription(), repository.findAll().getFirst().getDescription());
        assertEquals(task.isDone(), repository.findAll().getFirst().isDone());
        assertEquals(task.getPriority(), repository.findAll().getFirst().getPriority());
        assertEquals(task.getDueDate(), repository.findAll().getFirst().getDueDate());
    }

    @Test
    void findByIdReturnExistingTask() {
        Task task = new Task("Opis", Priority.HIGH, null);
        repository.add(task);

        assertEquals(task, repository.findById(1).get());
    }

    @Test
    void findByIdReturnEmptyOptional() {
        assertEquals(Optional.empty(), repository.findById(-1));
    }

    @Test
    void deleteByIdDeleteTask() {
        Task task = new Task("Opis", Priority.HIGH, null);
        repository.add(task);

        assertTrue(repository.deleteById(task.getId()));
    }

    @Test
    void deleteByIdReturnFalse() {
        assertFalse(repository.deleteById(-1));
    }

    @Test
    void findAllWithPredicateReturnFilteredTasks() {
        Task task1 = new Task("Opis1", Priority.HIGH, null);
        Task task2 = new Task("Opis2", Priority.LOW, null);
        Task task3 = new Task("Opis3", Priority.LOW, null);
        Task task4 = new Task("Opis4", Priority.MEDIUM, null);

        repository.add(task1);
        repository.add(task2);
        repository.add(task3);
        repository.add(task4);

        assertEquals(List.of(task2, task3), repository.findAll(t -> t.getPriority().equals(Priority.LOW)));
    }

    @Test
    void markAsDoneChangeDone() {
        Task task = new Task("Opis", Priority.HIGH, null);

        TaskManager manager = new TaskManager(repository);
        manager.addTask(task);
        manager.markAsDone(task.getId());

        assertTrue(manager.getTasks().getFirst().isDone());
    }



}
