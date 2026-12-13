package tasks;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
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
        repository.add(new Task("Opis", Priority.HIGH, null));
        Task task = Task.restore(1, "Opis", false, Priority.HIGH, null);

        assertEquals(List.of(task), repository.findAll());
        assertEquals(task.getDescription(), repository.findAll().getFirst().getDescription());
        assertEquals(task.isDone(), repository.findAll().getFirst().isDone());
        assertEquals(task.getPriority(), repository.findAll().getFirst().getPriority());
        assertEquals(task.getDueDate(), repository.findAll().getFirst().getDueDate());
    }


}
