package tasks;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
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

    @GetMapping
    public List<TaskResponse> getTasks(@RequestParam(required = false) Priority priority,
                                       @RequestParam(required = false) String sort) {
        List<Task> tasks;

        if (priority != null) {
            tasks = taskService.getTasksByPriority(priority);
        } else if ("priority".equals(sort)) {
            tasks = taskService.getTasksSortedByPriority();
        } else {
            tasks = taskService.getTasks();
        }

        return taskResponsesList(tasks);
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

    @PostMapping
    public ResponseEntity<TaskResponse> create(@RequestBody CreateTaskRequest request) {
        Priority priority = request.priority() != null ? request.priority() :
                Priority.LOW;

        Task saved = taskService.addTask(new Task(request.description(), priority, request.dueDate()));

        return ResponseEntity
                .created((URI.create("/tasks/" + saved.getId())))
                .body(TaskResponse.from(saved));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        taskService.deleteTask(id);
    }

    @PatchMapping("/{id}/done")
    public TaskResponse update(@PathVariable int id) {
        return TaskResponse.from(taskService.markAsDone(id));
    }


}
