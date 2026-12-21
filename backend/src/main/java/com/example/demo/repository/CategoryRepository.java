package com.example.demo.repository;

import com.example.demo.entity.Category;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long> {

    @Query("""
    SELECT c FROM Category c
    WHERE c.workspaceId = :workspaceId
    AND (:includeInactive = true OR c.active = true)
    ORDER BY c.name
    """)
    List<Category> list(@Param("workspaceId")long workspaceId,@Param("includeInactive")boolean includeInactive);

    @Query("SELECT COUNT(t)>0 FROM Ticket t WHERE t.workspaceId = :workspaceId AND t.category.id = :id")
    boolean hasTickets(@Param("workspaceId")long workspaceId,@Param("id")long id);

    Optional<Category> findByWorkspaceIdAndId(long workspaceId,long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Category> findLockedByWorkspaceIdAndId(long workspaceId,long id);

    @Modifying
    @Query("DELETE FROM Category c WHERE c.workspaceId = :workspaceId")
    void deleteByWorkspace(@Param("workspaceId")long workspaceId);
}
