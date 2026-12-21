package com.example.demo.security;

import com.example.demo.enums.Role;

public final class RolePolicy {

    private RolePolicy(){}

    public static boolean canManage(Role caller,Role target){
        return switch(caller){
            case OWNER -> target!=Role.OWNER;
            case ADMIN -> target==Role.AGENT;
            case AGENT -> false;
        };
    }

    public static boolean canChangeRole(Role caller,Role target){
        return caller==Role.OWNER && target!=Role.OWNER;
    }
}
