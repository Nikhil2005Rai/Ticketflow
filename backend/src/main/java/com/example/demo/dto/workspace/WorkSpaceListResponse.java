package com.example.demo.dto.workspace;

import com.example.demo.enums.Role;
import com.example.demo.dto.member.MyTicket;

import java.time.Instant;
import java.util.Map;

public record WorkSpaceListResponse(
        long id, String name, String slug, String description, Role role,
        boolean available, Instant lastActivityAt, Map<String,Integer> stats, MyTicket myCurrentTicket
) {
}
