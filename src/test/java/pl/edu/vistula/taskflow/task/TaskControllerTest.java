package pl.edu.vistula.taskflow.task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.vistula.taskflow.shared.exception.ResourceNotFoundException;
import pl.edu.vistula.taskflow.task.api.TaskController;
import pl.edu.vistula.taskflow.task.api.TaskRequest;
import pl.edu.vistula.taskflow.task.api.TaskResponse;
import pl.edu.vistula.taskflow.task.domain.Priority;
import pl.edu.vistula.taskflow.task.service.TaskService;

import java.time.Instant;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TaskService service;

    @Test
    void createsTaskAndReturns201() throws Exception {
        TaskResponse response = new TaskResponse(1L, "Write tests", null, false, Priority.HIGH, LocalDate.of(2027, 1, 2),
                false, null, null, null, Instant.now(), Instant.now());
        when(service.create(any(TaskRequest.class))).thenReturn(response);

        mvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Write tests\",\"priority\":\"HIGH\",\"dueDate\":\"2027-01-02\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Write tests"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void rejectsBlankTitleWithFieldError() throws Exception {
        mvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \",\"priority\":\"LOW\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").value("Title is required"));

        verify(service, never()).create(any());
    }

    @Test
    void rejectsUnknownPriority() throws Exception {
        mvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Task\",\"priority\":\"URGENT\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns404ForMissingTask() throws Exception {
        when(service.find(99L)).thenThrow(new ResourceNotFoundException("Task", 99L));

        mvc.perform(get("/api/v1/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task with id 99 not found"));
    }

    @Test
    void deletesTask() throws Exception {
        mvc.perform(delete("/api/v1/tasks/5"))
                .andExpect(status().isNoContent());

        verify(service).delete(5L);
    }
}
