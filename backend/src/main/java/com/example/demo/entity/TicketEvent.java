package com.example.demo.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Entity
@Table(name="ticket_events")
public class TicketEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workspace_id")
    private long workspaceId;

    @Column(name = "ticket_id")
    private long ticketId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="actor_member_id")
    private Member actor;

    @Column(name = "event_type")
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String,?> payload;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);

    public TicketEvent(){}

    public TicketEvent(long workspaceId,long ticketId,Member actor,String eventType,Map<String,?> payload){
        this.workspaceId=workspaceId;
        this.ticketId=ticketId;
        this.actor=actor;
        this.eventType=eventType;
        this.payload=payload;
    }

    public Long memberId(String key){
        Object value = payload.get(key);
        return value instanceof Number number ? number.longValue() : null;
    }

    public Long getId() {
        return id;
    }

    public long getWorkspaceId() {
        return workspaceId;
    }

    public long getTicketId() {
        return ticketId;
    }

    public Member getActor() {
        return actor;
    }

    public String getEventType() {
        return eventType;
    }

    public Map<String,?> getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
