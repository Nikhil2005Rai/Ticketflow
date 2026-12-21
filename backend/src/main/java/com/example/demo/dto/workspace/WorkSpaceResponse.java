package com.example.demo.dto.workspace;

import com.example.demo.enums.Role;

public record WorkSpaceResponse(long id, String name, String slug, String description, Role role, boolean available) {
}
