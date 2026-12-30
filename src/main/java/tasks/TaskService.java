package tasks;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Task addTask(Task task) {
        return repository.save(task);
    }

    @Transactional
    public void deleteTask(int id) {
        Task task = getTask(id);
        repository.delete(task);
    }

    @Transactional
    public Task markAsDone(int id) {
        Task task = getTask(id);
        task.markAsDone();
        return task;


    }

    public List<Task> getTasks() {
        return repository.findAllByOrderById();
    }

    public List<Task> getTasksSortedByPriority() {
        List<Task> tasks = new ArrayList<>(repository.findAll());

        tasks.sort(Comparator.comparing(Task::getPriority).reversed().thenComparing(Task::getId));

        return tasks;
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return repository.findByPriorityOrderById(priority);
    }

    public List<Task> getOverdueTasks() {
        return repository.findByDoneFalseAndDueDateBeforeOrderById(LocalDate.now());
    }

    public TaskStatistics getStatistics() {

        List<Task> tasks = repository.findAll();

        long numberOfTasks = tasks.size();
        if(numberOfTasks == 0) return new TaskStatistics(0, 0, Map.of());

        long numberOfCompletedTasks = tasks.stream()
                .filter(Task::isDone)
                .count();

        Map<Priority, Long> tasksPerPriority = tasks.stream()
                .collect(Collectors.groupingBy(Task::getPriority, TreeMap::new, Collectors.counting()));

        return new TaskStatistics(numberOfTasks, numberOfCompletedTasks, tasksPerPriority);

    }

    public List<Task> getTasksContaining(String text) {
        return repository.findByDescriptionContainingIgnoreCaseOrderById(text);
    }

    public Task getTask(int id){
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task with id: " + id + " not found."));
    }


}
