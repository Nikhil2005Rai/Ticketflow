package com.example.demo.entity;

import com.example.demo.enums.Role;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name="workspace_members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="workspace_id")
    private WorkSpace workspace;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean active = true;

    private boolean available;

    @Column(name = "joined_at",insertable = false,updatable = false)
    private Instant joinedAt;

    public Member(){}

    public Member(WorkSpace workspace,User user,Role role){
        this.workspace=workspace;
        this.user=user;
        this.role=role;
    }

    public Long getId() {
        return id;
    }

    public WorkSpace getWorkspace() {
        return workspace;
    }

    public User getUser() {
        return user;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }
}
