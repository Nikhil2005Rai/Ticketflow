package com.example.demo.entity;

import com.example.demo.enums.InvitationStatus;
import com.example.demo.enums.Role;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name="workspace_invitations")
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="workspace_id")
    private WorkSpace workspace;

    @Column(name = "invited_by_member_id")
    private long invitedByMemberId;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(name = "token_hash")
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    private InvitationStatus status = InvitationStatus.PENDING;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "created_at",insertable = false,updatable = false)
    private Instant createdAt;

    public Invitation(){}

    public Invitation(WorkSpace workspace,long invitedByMemberId,Role role,String tokenHash){
        this.workspace=workspace;
        this.invitedByMemberId=invitedByMemberId;
        this.role=role;
        this.tokenHash=tokenHash;
        this.expiresAt = Instant.now().plus(24,ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
    }

    public void revoke(){
        status = InvitationStatus.REVOKED;
    }

    public void accept(Instant now){
        status = InvitationStatus.ACCEPTED;
        acceptedAt = now;
    }

    public InvitationStatus statusAt(Instant now){
        return status==InvitationStatus.PENDING && !expiresAt.isAfter(now) ? InvitationStatus.EXPIRED : status;
    }

    public Long getId() {
        return id;
    }

    public WorkSpace getWorkspace() {
        return workspace;
    }

    public long getInvitedByMemberId() {
        return invitedByMemberId;
    }

    public Role getRole() {
        return role;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
