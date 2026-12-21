package com.example.demo.entity;

import com.example.demo.dto.ticket.TicketRequest;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name="tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workspace_id")
    private long workspaceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="creator_member_id")
    private Member creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="assigned_member_id")
    private Member assignee;

    @Column(name = "assigned_user_id")
    private Long assignedUserId;

    // MySQL fills this only while the agent is busy.
    @Column(name = "active_user_id",insertable = false,updatable = false)
    private Long activeUserId;

    private String title;

    private String description;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_email")
    private String customerEmail;

    private String priority;

    private String status = "OPEN";

    @Column(name = "resolution_summary")
    private String resolutionSummary;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    public Ticket(){}

    public Ticket(long workspaceId,Member creator,Category category,TicketRequest request){
        this.workspaceId=workspaceId;
        this.creator=creator;
        edit(category,request);
        createdAt = updatedAt;
    }

    private static Instant now(){
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    public void edit(Category category,TicketRequest request){
        this.category=category;
        title = request.title();
        description = request.description();
        customerName = request.customerName();
        customerEmail = request.customerEmail();
        priority = request.priority();
        dueAt = request.dueAt();
        updatedAt = now();
    }

    public void assign(Member agent,String nextStatus){
        status = nextStatus;
        updatedAt = now();
        assignee = agent;
        assignedUserId = agent==null ? null : agent.getUser().getId();
        assignedAt = agent==null ? null : updatedAt;
        acceptedAt = null;
        startedAt = null;
        resolvedAt = null;
        closedAt = null;
        resolutionSummary = null;
    }

    public void transition(String action,String nextStatus,String summary){
        status = nextStatus;
        updatedAt = now();
        switch(action){
            case "accept" -> acceptedAt = updatedAt;
            case "start" -> startedAt = updatedAt;
            case "resolve" -> {
                resolvedAt = updatedAt;
                resolutionSummary = summary;
            }
            case "close" -> closedAt = updatedAt;
            case "decline","reopen" -> assign(null,nextStatus);
            case "hold","resume" -> { /* Keep the original start time. */ }
            default -> throw new IllegalArgumentException("Unknown lifecycle action");
        }
    }

    public Long getId() {
        return id;
    }

    public long getWorkspaceId() {
        return workspaceId;
    }

    public Category getCategory() {
        return category;
    }

    public Member getCreator() {
        return creator;
    }

    public Member getAssignee() {
        return assignee;
    }

    public Long getAssignedUserId() {
        return assignedUserId;
    }

    public Long getActiveUserId() {
        return activeUserId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public String getResolutionSummary() {
        return resolutionSummary;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(Instant acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }
}
