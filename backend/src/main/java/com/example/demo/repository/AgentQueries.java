package com.example.demo.repository;

import com.example.demo.entity.Member;
import com.example.demo.entity.User;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.dto.member.CurrentTicket;
import com.example.demo.dto.member.MemberMeResponse;
import com.example.demo.dto.member.MemberResponse;
import com.example.demo.dto.member.MyTicket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AgentQueries {

    private final EntityManager em;

    public AgentQueries(EntityManager em){
        this.em=em;
    }

    private record Row(Member member, Long ticketId, String title, String status) {
    }

    public List<MemberResponse> list(long workspaceId,boolean assignable){
        return rows(workspaceId,null,assignable).stream().map(this::buildResponse).toList();
    }

    public MemberResponse member(long workspaceId,long memberId){
        return buildResponse(row(workspaceId,memberId));
    }

    public MemberMeResponse me(long workspaceId,long memberId){
        Row row = row(workspaceId,memberId);
        Member member = row.member();
        MyTicket ticket = null;
        if(row.ticketId()!=null){
            ticket = new MyTicket(row.ticketId(),row.title(),row.status());
        }
        return new MemberMeResponse(memberId,member.getRole(),member.isAvailable(),member.isActive(),ticket);
    }

    private Row row(long workspaceId,long memberId){
        List<Row> matches = rows(workspaceId,memberId,false);
        if(matches.isEmpty()) throw missing();
        return matches.getFirst();
    }

    // ticket sirf is workspace ka dikhao, par agent kahin bhi busy ho toh assign nahi kar sakte
    private List<Row> rows(long workspaceId,Long memberId,boolean assignable){
        return em.createQuery("""
                SELECT m, t.id, t.title, t.status FROM Member m JOIN FETCH m.user
                LEFT JOIN Ticket t ON t.assignee = m AND t.activeUserId IS NOT NULL
                WHERE m.workspace.id = :workspaceId AND (:memberId IS NULL OR m.id = :memberId)
                AND (:assignable = false OR (m.role = AGENT AND m.active AND m.available AND NOT EXISTS
                    (SELECT 1 FROM Ticket other WHERE other.activeUserId = m.user.id)))
                ORDER BY m.id
                """, Row.class)
                .setParameter("workspaceId",workspaceId)
                .setParameter("memberId",memberId)
                .setParameter("assignable",assignable)
                .getResultList();
    }

    public void lockUser(long workspaceId,long memberId){
        User user = em.createQuery("""
                SELECT u FROM User u WHERE u.id =
                    (SELECT m.user.id FROM Member m WHERE m.workspace.id = :workspaceId AND m.id = :memberId)
                """, User.class)
                .setParameter("workspaceId",workspaceId)
                .setParameter("memberId",memberId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getSingleResultOrNull();
        if(user==null) throw missing();
    }

    public boolean busy(long userId){
        return em.createQuery("SELECT COUNT(t)>0 FROM Ticket t WHERE t.activeUserId = :userId", Boolean.class)
                .setParameter("userId",userId)
                .getSingleResult();
    }

    public void setAvailability(long workspaceId,long memberId,boolean available){
        lockUser(workspaceId,memberId);
        Member member = em.find(Member.class,memberId);
        em.refresh(member);
        if(!member.isActive() || member.getRole()!=Role.AGENT){
            throw ApiException.forbidden("Only active agents can change availability.");
        }
        member.setAvailable(available);
    }

    private MemberResponse buildResponse(Row row){
        Member member = row.member();
        User user = member.getUser();
        CurrentTicket ticket = row.ticketId()==null ? null : new CurrentTicket(row.ticketId(),row.title());
        return new MemberResponse(member.getId(),user.getId(),user.getName(),user.getEmail(),member.getRole(),member.isActive(),member.isAvailable(),member.getJoinedAt(),ticket);
    }

    private ApiException missing(){
        return new ApiException(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND","Member not found.");
    }
}
