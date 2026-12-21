package com.example.demo.service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.dashboard.AgentStats;
import com.example.demo.dto.dashboard.DashboardResponse;
import com.example.demo.dto.dashboard.PriorityCount;
import com.example.demo.dto.dashboard.StatusCount;
import com.example.demo.enums.Role;
import com.example.demo.security.AccessControl;

import jakarta.persistence.EntityManager;

@Service
public class DashboardService {

    private static final List<String> STATUSES = List.of("OPEN","ASSIGNED","ACCEPTED","IN_PROGRESS","ON_HOLD","RESOLVED","CLOSED");
    private static final List<String> PRIORITIES = List.of("CRITICAL","HIGH","MEDIUM","LOW");

    private final EntityManager em;
    private final AccessControl access;

    public DashboardService(EntityManager em,AccessControl access){
        this.em=em;
        this.access=access;
    }

    @Transactional(readOnly = true)
    public DashboardResponse get(long workspaceId){
        var caller = access.require(workspaceId);
        boolean isAgent = caller.role()==Role.AGENT;
        Long agentId = isAgent ? caller.memberId() : null;

        var counts = em.createQuery("""
                SELECT t.status, COUNT(t),
                    COUNT(CASE WHEN t.dueAt < :now AND t.status NOT IN ('RESOLVED','CLOSED') THEN 1 END)
                FROM Ticket t WHERE t.workspaceId = :id AND (:agentId IS NULL OR t.assignee.id = :agentId)
                GROUP BY t.status
                """, StatusCount.class)
                .setParameter("id",workspaceId)
                .setParameter("agentId",agentId)
                .setParameter("now",Instant.now())
                .getResultList();

        // group by me zero wale status nahi aate, pehle sabko 0 rakh lo
        var statuses = emptyCounts(STATUSES);
        long overdue = 0;
        for(StatusCount row : counts){
            statuses.put(row.status(),row.total());
            overdue += row.overdue();
        }

        if(isAgent) return new DashboardResponse(statuses,overdue,null,null,null);

        return new DashboardResponse(statuses,overdue,priorities(workspaceId),statuses.get("OPEN"),agentStats(workspaceId));
    }

    private Map<String,Long> emptyCounts(List<String> labels){
        Map<String,Long> counts = new LinkedHashMap<>();
        for(String label : labels) counts.put(label,0L);
        return counts;
    }

    private Map<String,Long> priorities(long workspaceId){
        var priorityCounts = emptyCounts(PRIORITIES);
        
        var counts = em.createQuery("""
                SELECT t.priority, COUNT(t) FROM Ticket t
                WHERE t.workspaceId = :id AND t.status NOT IN ('RESOLVED','CLOSED')
                GROUP BY t.priority
                """, PriorityCount.class)
                .setParameter("id",workspaceId)
                .getResultList();
        for(var row : counts) priorityCounts.put(row.priority(),row.total());
        return priorityCounts;
    }

    private AgentStats agentStats(long workspaceId){
        return em.createQuery("""
                SELECT COUNT(CASE WHEN m.available AND t.id IS NULL THEN 1 END), COUNT(t), COUNT(m)
                FROM Member m LEFT JOIN Ticket t ON t.activeUserId = m.user.id
                WHERE m.workspace.id = :id AND m.active AND m.role = AGENT
                """, AgentStats.class)
                .setParameter("id",workspaceId)
                .getSingleResult();
    }
}
