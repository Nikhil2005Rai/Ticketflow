package com.example.demo.dto.invitation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TokenRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}", message = "Invalid invitation link.") String token
) {
}
