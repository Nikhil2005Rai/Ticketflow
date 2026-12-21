package com.example.demo.dto.ticket;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

import java.time.Instant;
import java.util.List;

public record TicketDetail(
        @JsonUnwrapped TicketSummary summary, String description, String customerEmail, TicketPerson creator,
        Instant assignedAt, Instant acceptedAt, Instant startedAt, Instant resolvedAt, Instant closedAt,
        String resolutionSummary, List<String> allowedActions
) {
}
