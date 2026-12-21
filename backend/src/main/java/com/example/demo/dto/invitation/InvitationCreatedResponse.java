package com.example.demo.dto.invitation;

import com.example.demo.enums.Role;

import java.time.Instant;

public record InvitationCreatedResponse(long id, Role role, Instant expiresAt, String token) {
}
