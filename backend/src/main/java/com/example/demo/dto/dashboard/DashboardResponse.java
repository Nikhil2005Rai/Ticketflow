package com.example.demo.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DashboardResponse(
        Map<String,Long> byStatus, long overdue, Map<String,Long> byPriorityOpenAndActive,
        Long queueSize, AgentStats agents
) {
}
