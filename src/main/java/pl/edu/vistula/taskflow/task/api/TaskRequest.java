package pl.edu.vistula.taskflow.task.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import pl.edu.vistula.taskflow.task.domain.Priority;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,
        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,
        @NotNull(message = "Priority is required")
        Priority priority,
        LocalDate dueDate,
        @Positive(message = "Category id must be positive")
        Long categoryId,
        Boolean completed
) {
}
