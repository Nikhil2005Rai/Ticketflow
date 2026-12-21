package com.example.demo.repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jooq.DSLContext;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import org.springframework.stereotype.Repository;

import com.example.demo.dto.member.MyTicket;
import com.example.demo.dto.workspace.WorkSpaceListResponse;
import com.example.demo.entity.Member;
import com.example.demo.entity.Ticket;
import com.example.demo.enums.Role;

import jakarta.persistence.EntityManager;

@Repository
public class WorkSpaceHubQueries {

    private final EntityManager em;
    private final DSLContext db;

    public WorkSpaceHubQueries(EntityManager em,DSLContext db){
        this.em=em;
        this.db=db;
    }

    public List<WorkSpaceListResponse> list(long userId,List<Member> joined){
        if(joined.isEmpty()) return List.of();
        List<Long> ids = new ArrayList<>();
        List<Long> managedWorkspaces = new ArrayList<>();
        boolean hasAgentRole = false;

        for(Member member : joined){
            long id = member.getWorkspace().getId();
            ids.add(id);
            if(member.getRole()==Role.AGENT) hasAgentRole = true;
            else managedWorkspaces.add(id);
        }

        var activity = lastActivity(ids);
        var stats = managedStats(managedWorkspaces);
        Ticket current = hasAgentRole ? currentTicket(userId) : null;

        List<WorkSpaceListResponse> result = new ArrayList<>();
        for(Member member : joined){
            var workspace = member.getWorkspace();
            long id = workspace.getId();
            MyTicket ticket = null;
            if(member.getRole()==Role.AGENT && current!=null && current.getWorkspaceId()==id){
                ticket = new MyTicket(current.getId(),current.getTitle(),current.getStatus());
            }
            Stats counts = stats.get(id);
            result.add(new WorkSpaceListResponse(id,workspace.getName(),workspace.getSlug(),
                    workspace.getDescription(),member.getRole(),member.isAvailable(),
                    activity.get(id),counts==null ? Map.of() : counts.values(),ticket));
        }
        return result;
    }

    private Map<Long,Instant> lastActivity(List<Long> ids){
        var workspace = field("workspace_id",Long.class);
        var latest = max(field("created_at",Instant.class));
        return db.select(workspace,latest).from("ticket_events")
                .where(workspace.in(ids)).groupBy(workspace).fetchMap(workspace,latest);
    }

    private record Stats(Long id, Long members, Long active, Long queue, Long overdue) {
        Map<String,Integer> values(){
            return Map.of("memberCount",members.intValue(),"activeTickets",active.intValue(),
                    "queueSize",queue.intValue(),"overdue",overdue.intValue());
        }
    }

    private Map<Long,Stats> managedStats(List<Long> ids){
        if(ids.isEmpty()) return Map.of();
        // Count each active member once, even if the workspace has no tickets.
        var rows = em.createQuery("""
                SELECT w.id,
                    (SELECT COUNT(m) FROM Member m WHERE m.workspace = w AND m.active),
                    COUNT(t), COUNT(CASE WHEN t.status = 'OPEN' THEN 1 END),
                    COUNT(CASE WHEN t.dueAt < :now THEN 1 END)
                FROM WorkSpace w LEFT JOIN Ticket t ON t.workspaceId = w.id AND t.status NOT IN ('RESOLVED','CLOSED')
                WHERE w.id IN :ids GROUP BY w.id
                """, Stats.class)
                .setParameter("ids",ids)
                .setParameter("now",Instant.now())
                .getResultList();

        Map<Long,Stats> stats = new HashMap<>();
        for(Stats row : rows) stats.put(row.id(),row);
        return stats;
    }

    private Ticket currentTicket(long userId){
        return em.createQuery("SELECT t FROM Ticket t WHERE t.activeUserId = :userId", Ticket.class)
                .setParameter("userId",userId)
                .getSingleResultOrNull();
    }
}
