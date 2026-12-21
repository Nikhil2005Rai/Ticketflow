package com.example.demo.dto.member;

import com.example.demo.enums.Role;

public record MemberMeResponse(long id, Role role, boolean available, boolean active, MyTicket currentTicket) {
}
