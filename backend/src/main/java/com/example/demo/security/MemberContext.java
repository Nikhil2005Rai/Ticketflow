package com.example.demo.security;

import com.example.demo.enums.Role;

public record MemberContext(long workspaceId, long memberId, long userId, Role role, boolean available) {
}
