package pl.edu.vistula.taskflow.category.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 50, message = "Name must be at most 50 characters")
        String name,
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Color must be a hex value like #2563eb")
        String color
) {
}
