package com.example.demo.dto.workspace;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkSpaceRequest(@NotBlank @Size(max = 100) String name, @Size(max = 500) String description) {
}
