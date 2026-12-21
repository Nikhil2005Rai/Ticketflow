package com.example.demo.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Pattern(regexp = "#[0-9a-fA-F]{6}", message = "Use a color like #64748b.") String color,
        @Size(max = 500) String description
) {
}
