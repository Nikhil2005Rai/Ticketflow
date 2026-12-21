package com.example.demo.repository;

import com.example.demo.entity.Ticket;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.security.MemberContext;
import com.example.demo.dto.ticket.TicketFilter;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket,Long> {

    @EntityGraph(attributePaths = {"category","assignee.user"})
    @Query("""
    SELECT t FROM Ticket t
    WHERE t.workspaceId = :workspaceId
    AND (:agentId IS NULL OR t.assignee.id = :agentId)
    AND (:#{#filter.view} <> 'queue' OR t.status = 'OPEN')
    AND (:#{#filter.status.isEmpty()} = true OR t.status IN :#{#filter.status})
    AND (:#{#filter.priority.isEmpty()} = true OR t.priority IN :#{#filter.priority})
    AND (:#{#filter.categoryId.isEmpty()} = true OR t.category.id IN :#{#filter.categoryId})
    AND (:#{#filter.assignedMemberId} IS NULL OR t.assignee.id = :#{#filter.assignedMemberId})
    AND (:#{#filter.createdFrom} IS NULL OR t.createdAt >= :#{#filter.createdFrom})
    AND (:#{#filter.createdTo} IS NULL OR t.createdAt < :#{#filter.createdTo})
    AND (:#{#filter.overdue} IS NULL OR :#{#filter.overdue} =
        CASE WHEN t.dueAt < :now AND t.status NOT IN ('RESOLVED','CLOSED') THEN true ELSE false END)
    AND (:#{#filter.q} IS NULL OR t.id = :searchId OR LOCATE(:#{#filter.q}, t.title) > 0
        OR LOCATE(:#{#filter.q}, t.customerName) > 0 OR LOCATE(:#{#filter.q}, t.customerEmail) > 0)
    """)
    Page<Ticket> search(@Param("workspaceId")long workspaceId,
                        @Param("agentId")Long agentId,
                        @Param("filter")TicketFilter filter,
                        @Param("searchId")Long searchId,
                        @Param("now")Instant now,
                        Pageable pageable);

    @Query("""
    SELECT t FROM Ticket t
    WHERE t.workspaceId = :workspaceId AND t.id = :id
    AND (:agentId IS NULL OR t.assignee.id = :agentId)
    """)
    Optional<Ticket> findVisible(@Param("workspaceId")long workspaceId,@Param("id")long id,@Param("agentId")Long agentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT t FROM Ticket t
    WHERE t.workspaceId = :workspaceId AND t.id = :id
    AND (:agentId IS NULL OR t.assignee.id = :agentId)
    """)
    Optional<Ticket> lockVisible(@Param("workspaceId")long workspaceId,@Param("id")long id,@Param("agentId")Long agentId);

    default Ticket require(MemberContext caller,long id,boolean lock){
        Long agentId = caller.role()==Role.AGENT ? caller.memberId() : null;
        var ticket = lock ? lockVisible(caller.workspaceId(),id,agentId) : findVisible(caller.workspaceId(),id,agentId);
        return ticket.orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"TICKET_NOT_FOUND","Ticket not found."));
    } 

    @Modifying
    @Query("DELETE FROM Ticket t WHERE t.workspaceId = :workspaceId")
    void deleteByWorkspace(@Param("workspaceId")long workspaceId);
}
