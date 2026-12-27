package tasks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getReturnsExistingTask() throws Exception {
        Task task = Task.restore(1, "Test", true, Priority.HIGH, LocalDate.parse("2027-06-06"));
        when(taskService.getTask(1)).thenReturn(task);

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Test"))
                .andExpect(jsonPath("$.done").value(true))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.dueDate").value("2027-06-06"));
    }

    @Test
    void getReturnsNotFoundForMissingTask() throws Exception {
        when(taskService.getTask(99)).thenThrow(new TaskNotFoundException("Not found"));

        mockMvc.perform(get("/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Not found"));
    }

    @Test
    void addTaskWithoutPriorityUsesLow() throws Exception {
        when(taskService.addTask(any(Task.class))).thenReturn(Task.restore(1, "Do", false, Priority.LOW, null));

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"description": "Do"}
                        """))
                .andExpect(status().isCreated());

        verify(taskService).addTask(argThat(task -> task.getPriority() == Priority.LOW));
    }

    @Test
    void addTaskReturnsCreatedTaskWithLocation() throws Exception {
        when(taskService.addTask(any(Task.class))).thenReturn(Task.restore(1, "Do", false, Priority.HIGH, null));

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"description": "Do", "priority": "HIGH", "dueDate": null}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tasks/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void addRejectsBlankDescriptionAndPastDate() throws Exception {
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"description": "", "priority": "HIGH", "dueDate": "2020-04-04"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.dueDate").exists());

        verify(taskService, never()).addTask(any());
    }

    @Test
    void addRejectsIncorrectPriority() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"description": "Test", "priority": "URGENT", "dueDate": "2027-04-04"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Request body is malformed or contains an invalid value."));

        verify(taskService, never()).addTask(any());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1);
    }

    @Test
    void unexpectedErrorDoesNotExposeDetails() throws Exception {
        when(taskService.getTask(1)).thenThrow(new IllegalStateException("secret"));

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Unexpected server error"));
    }
}
