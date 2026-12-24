package pl.edu.vistula.taskflow.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.edu.vistula.taskflow.category.repository.CategoryRepository;
import pl.edu.vistula.taskflow.shared.exception.InvalidReferenceException;
import pl.edu.vistula.taskflow.shared.exception.ResourceNotFoundException;
import pl.edu.vistula.taskflow.task.api.TaskRequest;
import pl.edu.vistula.taskflow.task.api.TaskResponse;
import pl.edu.vistula.taskflow.task.domain.Priority;
import pl.edu.vistula.taskflow.task.domain.Task;
import pl.edu.vistula.taskflow.task.repository.TaskRepository;
import pl.edu.vistula.taskflow.task.service.TaskService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-24T10:00:00Z"), ZoneOffset.UTC);
    private TaskRepository tasks;
    private CategoryRepository categories;
    private TaskService service;

    @BeforeEach
    void setUp() {
        tasks = mock(TaskRepository.class);
        categories = mock(CategoryRepository.class);
        service = new TaskService(tasks, categories, clock);
    }

    @Test
    void rejectsUnknownCategory() {
        when(categories.findById(42L)).thenReturn(Optional.empty());
        TaskRequest request = new TaskRequest("Task", null, Priority.LOW, null, 42L, null);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(InvalidReferenceException.class)
                .hasMessageContaining("42");
        verify(tasks, never()).save(any());
    }

    @Test
    void trimsTitleAndMarksPastDueTaskAsOverdue() {
        when(tasks.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TaskRequest request = new TaskRequest("  Report  ", "  ", Priority.HIGH, LocalDate.of(2026, 12, 20), null, null);

        TaskResponse response = service.create(request);

        assertThat(response.title()).isEqualTo("Report");
        assertThat(response.description()).isNull();
        assertThat(response.overdue()).isTrue();
        assertThat(response.completed()).isFalse();
    }

    @Test
    void completedTaskIsNeverOverdue() {
        when(tasks.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TaskRequest request = new TaskRequest("Done", null, Priority.LOW, LocalDate.of(2026, 12, 1), null, true);

        TaskResponse response = service.create(request);

        assertThat(response.completed()).isTrue();
        assertThat(response.overdue()).isFalse();
    }

    @Test
    void throwsWhenDeletingMissingTask() {
        when(tasks.existsById(7L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(7L)).isInstanceOf(ResourceNotFoundException.class);
        verify(tasks, never()).deleteById(any());
    }
}
