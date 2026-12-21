package com.example.demo.repository;

import com.example.demo.entity.Member;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface MemberRepository extends JpaRepository<Member,Long> {

    @Query("SELECT m FROM Member m WHERE m.workspace.id = :workspaceId AND m.user.id = :userId AND m.active")
    Optional<Member> activeMembership(@Param("workspaceId")long workspaceId,@Param("userId")long userId);

    boolean existsByWorkspaceIdAndUserId(long workspaceId,long userId);

    @Query("""
    SELECT m FROM Member m JOIN FETCH m.workspace w
    WHERE m.user.id = :userId AND m.active = true
    ORDER BY w.name, w.id
    """)
    List<Member> joinedBy(@Param("userId")long userId);

    Optional<Member> findForAssignmentByWorkspaceIdAndId(long workspaceId,long id);

    @EntityGraph(attributePaths = "user")
    @Query("SELECT m FROM Member m WHERE m.workspace.id = :workspaceId AND m.id IN :ids")
    List<Member> membersById(@Param("workspaceId")long workspaceId,@Param("ids")Set<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Member> findByWorkspaceIdAndId(long workspaceId,long id);

    @Modifying
    @Query("DELETE FROM Member m WHERE m.workspace.id = :workspaceId")
    void deleteByWorkspace(@Param("workspaceId")long workspaceId);
}
