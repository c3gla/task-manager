package tasks;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/tasks")

public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    private List<TaskResponse> taskResponsesList(List<Task> tasks) {
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TaskResponse getTask(@PathVariable int id) {
        return TaskResponse.from(taskService.getTask(id));
    }

    // TODO(human): add an optional "sort" parameter (?sort=priority) and decide how it combines with "priority"
    @GetMapping
    public List<TaskResponse> getTasks(@RequestParam(required = false) Priority priority) {
        if(priority != null) return taskResponsesList(taskService.getTasksByPriority(priority));
        else return taskResponsesList(taskService.getTasks());
    }

    @GetMapping("/overdue")
    public List<TaskResponse> getOverdueTasks() {
        return taskResponsesList(taskService.getOverdueTasks());
    }

    @GetMapping("/search")
    public List<TaskResponse> getTasksContaining(@RequestParam String text) {
        return taskResponsesList(taskService.getTasksContaining(text));
    }

    @GetMapping("/statistics")
    public TaskStatistics getStatistics() {
        return taskService.getStatistics();
    }


}
