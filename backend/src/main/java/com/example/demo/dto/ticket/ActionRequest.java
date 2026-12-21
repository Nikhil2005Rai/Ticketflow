package com.example.demo.dto.ticket;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ActionRequest(
        @Positive Long memberId,
        @Size(max = 2000) String reason,
        @Size(max = 10000) String resolutionSummary
) {
}
