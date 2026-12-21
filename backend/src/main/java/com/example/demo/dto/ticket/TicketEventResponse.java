package com.example.demo.dto.ticket;

import java.time.Instant;
import java.util.Map;

public record TicketEventResponse(
        long id, String eventType, Map<String,?> payload, TicketPerson actor, String assigneeName,
        String previousAssigneeName, Instant createdAt
) {
}
