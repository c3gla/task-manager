package tasks;

import java.util.*;
import java.util.function.Predicate;

public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Task add(Task task) {
        if (!Objects.isNull(task.getId())) throw new IllegalArgumentException("Task cannot have an id");

        int newId = nextId++;
        Task t = Task.restore(newId, task.getDescription(), task.isDone(), task.getPriority(), task.getDueDate().orElse(null));
        tasks.put(newId, t);

        return t;
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }


    @Override
    public List<Task> findAll(Predicate<Task> condition) {

        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (condition.test(task)) {
                result.add(task);
            }
        }
        return result;
    }

    @Override
    public boolean deleteById(int id) {

        return tasks.remove(id) != null;
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public void update(Task task) {
        tasks.replace(task.getId(), task);
    }

}
