package com.example.demo.dto.invitation;

import com.example.demo.enums.InvitationStatus;
import com.example.demo.enums.Role;

import java.time.Instant;

public record InvitationResponse(long id, Role role, InvitationStatus status, Instant createdAt, Instant expiresAt) {
}
