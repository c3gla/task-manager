package tasks;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface TaskRepository {

    void add(Task task);
    List<Task> findAll();
    List<Task> findAll(Predicate<Task> condition);
    boolean deleteById(int id);
    Optional<Task> findById(int id);
    void update(Task task);



}
