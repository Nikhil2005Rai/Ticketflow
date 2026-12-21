package com.example.demo.security;

import com.example.demo.entity.Member;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.MemberRepository;
import com.example.demo.dto.auth.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class AccessControl {

    private final MemberRepository memberRepository;

    public AccessControl(MemberRepository memberRepository){
        this.memberRepository=memberRepository;
    }

    public long currentUserId(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !(auth.getPrincipal() instanceof AuthUser user)){
            throw new ApiException(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Please sign in.");
        }
        return user.id();
    }

    public MemberContext require(long workspaceId,Role... allowed){
        long userId = currentUserId();
        Member member = memberRepository.activeMembership(workspaceId,userId)
                .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"WORKSPACE_NOT_FOUND","Workspace not found."));
        if(allowed.length>0 && !Arrays.asList(allowed).contains(member.getRole())){
            throw ApiException.forbidden("You do not have access to this action.");
        }
        return new MemberContext(workspaceId,member.getId(),userId,member.getRole(),member.isAvailable());
    }
}
