package pl.edu.vistula.taskflow.task.api;

import pl.edu.vistula.taskflow.task.domain.Priority;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String title,
        String description,
        boolean completed,
        Priority priority,
        LocalDate dueDate,
        boolean overdue,
        Long categoryId,
        String categoryName,
        String categoryColor,
        Instant createdAt,
        Instant updatedAt
) {
}
