package com.example.demo.dto.workspace;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWorkSpaceRequest(
        @Size(max = 100) @Pattern(regexp = "(?s).*\\S.*", message = "Enter a name.") String name,
        @Size(max = 500) String description
) {
}
