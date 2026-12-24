package pl.edu.vistula.taskflow.category.api;

public record CategoryResponse(Long id, String name, String color, long taskCount) {
}
