package com.example.demo.dto.member;

import com.example.demo.enums.Role;

import java.time.Instant;

public record MemberResponse(
        long id, long userId, String name, String email, Role role, boolean active,
        boolean available, Instant joinedAt, CurrentTicket currentTicket
) {
}
