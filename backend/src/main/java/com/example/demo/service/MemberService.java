package com.example.demo.service;

import com.example.demo.entity.Member;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.AgentQueries;
import com.example.demo.repository.MemberRepository;
import com.example.demo.security.AccessControl;
import com.example.demo.security.RolePolicy;
import com.example.demo.dto.member.MemberMeResponse;
import com.example.demo.dto.member.MemberResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class MemberService {

    private final MemberRepository memberRepository;
    private final AccessControl access;
    private final AgentQueries agents;

    public MemberService(MemberRepository memberRepository,AccessControl access,AgentQueries agents){
        this.memberRepository=memberRepository;
        this.access=access;
        this.agents=agents;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> list(long workspaceId,boolean assignable){
        access.require(workspaceId,Role.OWNER,Role.ADMIN);
        return agents.list(workspaceId,assignable);
    }

    @Transactional(readOnly = true)
    public MemberMeResponse me(long workspaceId){
        var caller = access.require(workspaceId);
        return agents.me(workspaceId,caller.memberId());
    }

    public void availability(long workspaceId,boolean available){
        var caller = access.require(workspaceId,Role.AGENT);
        agents.setAvailability(workspaceId,caller.memberId(),available);
    }

    public MemberResponse changeRole(long workspaceId,long memberId,Role role){
        var caller = access.require(workspaceId,Role.OWNER);
        Member target = target(workspaceId,memberId);
        if(!RolePolicy.canChangeRole(caller.role(),target.getRole()) || role==Role.OWNER){
            throw ApiException.forbidden("Workspace ownership cannot be changed.");
        }
        if(target.getRole()!=role) requireIdle(target);

        target.setRole(role);
        memberRepository.flush();
        return agents.member(workspaceId,memberId);
    }

    public MemberResponse setActive(long workspaceId,long memberId,boolean active){
        var caller = access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Member target = target(workspaceId,memberId);
        if(!RolePolicy.canManage(caller.role(),target.getRole())){
            throw ApiException.forbidden("You cannot change this member's access.");
        }
        if(!active && target.isActive()) requireIdle(target);
        target.setActive(active);
        memberRepository.flush();
        return agents.member(workspaceId,memberId);
    }

    private void requireIdle(Member target){
        // member id har workspace me alag hai, busy check user id se hoga
        long userId = target.getUser().getId();
        if(agents.busy(userId)){
            throw new ApiException(HttpStatus.CONFLICT,"MEMBER_HAS_ACTIVE_TICKET",
                    "This member has an active ticket. Unassign it before changing access.");
        }
    }

    private Member target(long workspaceId,long memberId){
        agents.lockUser(workspaceId,memberId);
        return memberRepository.findByWorkspaceIdAndId(workspaceId,memberId)
                .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND","Member not found."));
    }
}
