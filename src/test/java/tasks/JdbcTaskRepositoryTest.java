package tasks;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class JdbcTaskRepositoryTest {

    public JdbcTaskRepository repository;

    @BeforeEach
    void setUp() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:tasks" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'");
        repository = new JdbcTaskRepository(dataSource);
    }

    @Test
    void emptyBaseReturnEmptyList() {
        //repository.add(new Task("Opis", Priority.HIGH, null));
        assertEquals(List.of(), repository.findAll());
    }

    @Test
    void addedTaskReturnInFindAll() {
        Task task = new Task("Test", Priority.HIGH, LocalDate.of(2027, 6, 6));
        task.markAsDone();
        Task saved = repository.add(task);

        assertEquals(List.of(saved), repository.findAll());
        assertEquals(saved.getDescription(), repository.findAll().getFirst().getDescription());
        assertEquals(saved.isDone(), repository.findAll().getFirst().isDone());
        assertEquals(saved.getPriority(), repository.findAll().getFirst().getPriority());
        assertEquals(saved.getDueDate(), repository.findAll().getFirst().getDueDate());
    }

    @Test
    void findByIdReturnExistingTask() {
        Task task = new Task("Opis", Priority.HIGH, null);
        Task saved = repository.add(task);

        assertEquals(saved, repository.findById(saved.getId()).get());
    }

    @Test
    void findByIdReturnEmptyOptional() {
        assertEquals(Optional.empty(), repository.findById(-1));
    }

    @Test
    void deleteByIdDeleteTask() {
        Task task = new Task("Opis", Priority.HIGH, null);
        Task saved = repository.add(task);

        assertTrue(repository.deleteById(saved.getId()));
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

        Task saved1 = repository.add(task1);
        Task saved2 = repository.add(task2);
        Task saved3 = repository.add(task3);
        Task saved4 = repository.add(task4);

        assertEquals(List.of(saved2, saved3), repository.findAll(t -> t.getPriority().equals(Priority.LOW)));
    }

    @Test
    void markAsDoneChangeDone() {
        Task task = new Task("Opis", Priority.HIGH, null);

        TaskService manager = new TaskService(repository);
        Task saved = manager.addTask(task);
        manager.markAsDone(saved.getId());

        assertTrue(manager.getTasks().getFirst().isDone());
    }





}
