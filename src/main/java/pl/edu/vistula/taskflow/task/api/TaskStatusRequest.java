package pl.edu.vistula.taskflow.task.api;

import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(@NotNull(message = "Completed flag is required") Boolean completed) {
}
