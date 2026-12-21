package com.example.demo.dto.auth;

import com.example.demo.entity.User;

public record AuthUser(long id, String name, String email) {
    public static AuthUser from(User user){
        return new AuthUser(user.getId(),user.getName(),user.getEmail());
    }
}
