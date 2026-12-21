package com.example.demo.service;

import com.example.demo.entity.Invitation;
import com.example.demo.entity.Member;
import com.example.demo.entity.WorkSpace;
import com.example.demo.enums.InvitationStatus;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.InvitationRepository;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkSpaceRepository;
import com.example.demo.security.AccessControl;
import com.example.demo.security.RolePolicy;
import com.example.demo.dto.invitation.InvitationCreatedResponse;
import com.example.demo.dto.invitation.InvitationPreviewResponse;
import com.example.demo.dto.invitation.InvitationResponse;
import com.example.demo.dto.invitation.JoinedResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

@Service
public class InvitationService {

    private final SecureRandom random = new SecureRandom();
    private final InvitationRepository invitationRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final WorkSpaceRepository workSpaceRepository;
    private final AccessControl access;

    public InvitationService(InvitationRepository invitationRepository,MemberRepository memberRepository,UserRepository userRepository,WorkSpaceRepository workSpaceRepository,AccessControl access){
        this.invitationRepository=invitationRepository;
        this.memberRepository=memberRepository;
        this.userRepository=userRepository;
        this.workSpaceRepository=workSpaceRepository;
        this.access=access;
    }

    @Transactional
    public InvitationCreatedResponse create(long workspaceId,Role role){
        var caller = access.require(workspaceId,Role.OWNER,Role.ADMIN);
        if(!RolePolicy.canManage(caller.role(),role)){
            throw ApiException.forbidden("You cannot invite someone to this role.");
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        WorkSpace workSpace = workSpaceRepository.getReferenceById(workspaceId);
        // asli token sirf link banate waqt milega, db me bas hash jayega
        Invitation invite = invitationRepository.save(new Invitation(workSpace,caller.memberId(),role,hash(token)));
        return new InvitationCreatedResponse(invite.getId(),role,invite.getExpiresAt(),token);
    }

    @Transactional(readOnly = true)
    public List<InvitationResponse> list(long workspaceId){
        access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Instant now = Instant.now();
        return invitationRepository.findByWorkspaceIdOrderByIdDesc(workspaceId).stream()
                .map(i -> new InvitationResponse(i.getId(),i.getRole(),i.statusAt(now),i.getCreatedAt(),i.getExpiresAt()))
                .toList();
    }

    @Transactional
    public void revoke(long workspaceId,long id){
        access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Invitation invite = invitationRepository.findByWorkspaceIdAndId(workspaceId,id).orElseThrow(this::missing);
        requirePending(invite);
        invite.revoke();
    }

    @Transactional(readOnly = true)
    public InvitationPreviewResponse preview(String token){
        Invitation invite = invitationRepository.findByTokenHash(hash(token)).orElseThrow(this::missing);
        WorkSpace workSpace = checkInvitation(invite,access.currentUserId());
        return new InvitationPreviewResponse(workSpace.getName(),invite.getRole(),InvitationStatus.PENDING);
    }

    @Transactional
    public JoinedResponse accept(String token){
        long userId = access.currentUserId();
        // do log ek hi link saath me khol sakte hain, accept ek hi kar payega
        Invitation invite = invitationRepository.findLockedByTokenHash(hash(token)).orElseThrow(this::missing);
        WorkSpace workSpace = checkInvitation(invite,userId);
        Instant now = Instant.now();
        if(!invite.getExpiresAt().isAfter(now)) throw expired();
        invite.accept(now);
        memberRepository.save(new Member(workSpace,userRepository.getReferenceById(userId),invite.getRole()));
        return new JoinedResponse(workSpace.getId(),workSpace.getSlug());
    }

    private void requirePending(Invitation invite){
        switch(invite.statusAt(Instant.now())){
            case ACCEPTED -> throw new ApiException(HttpStatus.CONFLICT,"INVITE_USED","This invitation has already been used.");
            case REVOKED -> throw new ApiException(HttpStatus.GONE,"INVITE_REVOKED","This invitation was revoked.");
            case EXPIRED -> throw expired();
            case PENDING -> {}
        }
    }

    private WorkSpace checkInvitation(Invitation invite,long userId){
        requirePending(invite);
        WorkSpace workSpace = invite.getWorkspace();
        if(memberRepository.existsByWorkspaceIdAndUserId(workSpace.getId(),userId)) throw ApiException.alreadyMember();
        return workSpace;
    }

    private ApiException missing(){
        return new ApiException(HttpStatus.NOT_FOUND,"INVITE_NOT_FOUND","Invitation not found.");
    }

    private ApiException expired(){
        return new ApiException(HttpStatus.GONE,"INVITE_EXPIRED","This invitation has expired. Ask for a new link.");
    }

    private String hash(String token){
        try{
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        }catch(NoSuchAlgorithmException ex){
            throw new IllegalStateException(ex);
        }
    }
}
