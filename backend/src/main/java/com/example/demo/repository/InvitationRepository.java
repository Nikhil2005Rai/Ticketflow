package com.example.demo.repository;

import com.example.demo.entity.Invitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation,Long> {
    List<Invitation> findByWorkspaceIdOrderByIdDesc(long workspaceId);
    Optional<Invitation> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Invitation> findByWorkspaceIdAndId(long workspaceId,long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Invitation> findLockedByTokenHash(String tokenHash);

    @Modifying
    @Query("DELETE FROM Invitation i WHERE i.workspace.id = :workspaceId")
    void deleteByWorkspace(@Param("workspaceId")long workspaceId);
}
