package tasks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savedTaskEqualsReadTask() {

        Task saved = new Task("Buy milk", Priority.HIGH, LocalDate.now());
        saved.markAsDone();
        repository.save(saved);

        entityManager.flush();
        entityManager.clear();

        Task read = repository.findAll().getFirst();
        assertEquals(saved.getDescription(), read.getDescription());
        assertEquals(saved.getPriority(), read.getPriority());
        assertEquals(saved.getDueDate(), read.getDueDate());
        assertEquals(saved.isDone(), read.isDone());
    }

    @Test
    void findByPriorityOrderByIdReturnsCorrectTasks() {

        Task saved1 = repository.save(new Task("Buy milk", Priority.HIGH));
        Task saved2 = repository.save(new Task("Buy", Priority.HIGH));
        Task saved3 = repository.save(new Task("Clean", Priority.MEDIUM));

        assertEquals(List.of(saved1, saved2), repository.findByPriorityOrderById(Priority.HIGH));
    }


}
