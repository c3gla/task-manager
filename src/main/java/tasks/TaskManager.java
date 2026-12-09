package tasks;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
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

    private void printTasks(List<Task> tasks, String emptyMessage) {
        if(tasks.isEmpty()) System.out.println(emptyMessage);

        for(Task task : tasks) System.out.println(task);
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

    public void showTasks() {
        List<Task> tasks = repository.findAll();

        printTasks(tasks, "Brak zadań.");
    }

    public void showTasksSortedByPriority() {
        List<Task> tasks = repository.findAll();

        tasks.sort(Comparator.comparing(Task::getPriority).reversed().thenComparing(Task::getId));

        printTasks(tasks, "Brak zadań.");
    }

    public void showTasksByPriority(Priority priority) {
        List<Task> tasks = repository.findAll(task -> task.getPriority() == priority);

        printTasks(tasks, "Brak zadań o tym priorytecie.");
    }

    public List<Task> findOverdueTasks() {

        return repository.findAll(task -> !task.isDone() &&
                task.getDueDate().filter(d -> d.isBefore(LocalDate.now())).isPresent());
    }

    public void showOverdueTasks() {

        List<Task> tasks = findOverdueTasks();

        printTasks(tasks, "Brak zaległych zadań.");

    }

    public void showStatistics() {

        List<Task> tasks = repository.findAll();

        if(tasks.isEmpty()){
            System.out.println("Brak zadań.");
            return;
        }
        long numberOfTasks = tasks.size();

        long numberOfTasksCompleted = tasks.stream()
                .filter(Task::isDone)
                .count();

        Map<Priority, Long> groupedTasksByPriority = tasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));

        System.out.println("Wszystkie: " + numberOfTasks);
        System.out.println("Wykonane: " + numberOfTasksCompleted +
                " (" + String.format("%.2f", numberOfTasksCompleted *100.0 / numberOfTasks) + "%)");

        groupedTasksByPriority.forEach((p, l) -> System.out.print(p + ": " + l + " "));
        System.out.println();

    }

    public void showTasksContaining(String text) {
        List<Task> tasks = repository.findAll(task -> task.getDescription().contains(text.toLowerCase()));

        printTasks(tasks, "Brak zadań zawierających: " + text + ".");
    }


}
