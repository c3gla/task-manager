package tasks;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class TaskManager {

    private final TaskRepository repository;

    public TaskManager(TaskRepository repository) {
        this.repository = repository;
    }

    public void addTask(Task task) {
        repository.add(task);
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }




    public void deleteTask(int id) {
        if(!repository.deleteById(id)) {
            throw new TaskNotFoundException("Zadanie o id "
            + id + " nie istnieje.");
        }
    }

    public void markAsDone(int id) {
        Task task = repository.findById(id).orElseThrow(
                () -> new TaskNotFoundException("Zadanie o id " + id + " nie istnieje."));

        task.markAsDone();

    }

    public List<Task> getTasks() {
        return repository.findAll();
    }

    public List<Task> getTasksSortedByPriority() {
        List<Task> tasks = repository.findAll();

        tasks.sort(Comparator.comparing(Task::getPriority).reversed().thenComparing(Task::getId));

        return tasks;
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return repository.findAll(task -> task.getPriority() == priority);
    }

    public List<Task> getOverdueTasks() {
        return repository.findAll(task -> !task.isDone() &&
                task.getDueDate().filter(d -> d.isBefore(LocalDate.now())).isPresent());
    }

    public TaskStatistics getStatistics() {

        List<Task> tasks = repository.findAll();

        long numberOfTasks = tasks.size();
        if(numberOfTasks == 0) throw new ArithmeticException("Brak zadań.");

        long numberOfCompletedTasks = tasks.stream()
                .filter(Task::isDone)
                .count();

        Map<Priority, Long> tasksPerPriority = tasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, TreeMap::new, Collectors.counting()));

        return new TaskStatistics(numberOfTasks, numberOfCompletedTasks, tasksPerPriority);

    }

    public List<Task> getTasksContaining(String text) {
        return repository.findAll(task -> task.getDescription().toLowerCase().contains(text.toLowerCase()));
    }


}
