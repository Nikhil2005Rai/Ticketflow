package com.example.demo.repository;

import com.example.demo.entity.TicketEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketEventRepository extends JpaRepository<TicketEvent,Long> {

    @Modifying
    @Query("DELETE FROM TicketEvent e WHERE e.workspaceId = :workspaceId AND e.ticketId = :ticketId")
    void deleteForTicket(@Param("workspaceId")long workspaceId,@Param("ticketId")long ticketId);

    @Modifying
    @Query("DELETE FROM TicketEvent e WHERE e.workspaceId = :workspaceId")
    void deleteByWorkspace(@Param("workspaceId")long workspaceId);

    @EntityGraph(attributePaths = "actor.user")
    @Query("""
    SELECT e FROM TicketEvent e
    WHERE e.workspaceId = :workspaceId AND e.ticketId = :ticketId
    ORDER BY e.createdAt, e.id
    """)
    Page<TicketEvent> timeline(@Param("workspaceId")long workspaceId,@Param("ticketId")long ticketId,Pageable pageable);

    @Query("SELECT e FROM TicketEvent e WHERE e.workspaceId = :workspaceId AND e.ticketId = :ticketId ORDER BY e.id")
    List<TicketEvent> creationOrder(@Param("workspaceId")long workspaceId,@Param("ticketId")long ticketId);
}
