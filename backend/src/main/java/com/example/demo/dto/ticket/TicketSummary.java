package com.example.demo.dto.ticket;

import java.time.Instant;

public record TicketSummary(
        long id, String title, String status, String priority, TicketCategory category, String customerName,
        TicketPerson assignee, Instant dueAt, boolean overdue, Instant createdAt, Instant updatedAt
) {
}
