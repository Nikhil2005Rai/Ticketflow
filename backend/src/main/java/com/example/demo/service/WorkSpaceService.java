package com.example.demo.service;

import com.example.demo.entity.Member;
import com.example.demo.entity.WorkSpace;
import com.example.demo.enums.Role;
import com.example.demo.repository.*;
import com.example.demo.security.AccessControl;
import com.example.demo.dto.workspace.WorkSpaceListResponse;
import com.example.demo.dto.workspace.WorkSpaceResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class WorkSpaceService {

    private final WorkSpaceRepository workSpaceRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final TicketEventRepository ticketEventRepository;
    private final CategoryRepository categoryRepository;
    private final InvitationRepository invitationRepository;
    private final WorkSpaceHubQueries hub;
    private final AccessControl access;

    public WorkSpaceService(WorkSpaceRepository workSpaceRepository,MemberRepository memberRepository,UserRepository userRepository,
                            TicketRepository ticketRepository,TicketEventRepository ticketEventRepository,CategoryRepository categoryRepository,
                            InvitationRepository invitationRepository,WorkSpaceHubQueries hub,AccessControl access){
        this.workSpaceRepository=workSpaceRepository;
        this.memberRepository=memberRepository;
        this.userRepository=userRepository;
        this.ticketRepository=ticketRepository;
        this.ticketEventRepository=ticketEventRepository;
        this.categoryRepository=categoryRepository;
        this.invitationRepository=invitationRepository;
        this.hub=hub;
        this.access=access;
    }

    public List<WorkSpaceListResponse> list(){
        long userId = access.currentUserId();
        return hub.list(userId,memberRepository.joinedBy(userId));
    }

    @Transactional
    public WorkSpaceResponse create(String name,String description){
        long userId = access.currentUserId();
        WorkSpace workSpace = workSpaceRepository.save(new WorkSpace(name,buildSlug(name),description));
        var owner = userRepository.getReferenceById(userId);
        memberRepository.save(new Member(workSpace,owner,Role.OWNER));
        return buildResponse(workSpace,Role.OWNER,false);
    }

    public WorkSpaceResponse get(long workspaceId){
        var caller = access.require(workspaceId);
        WorkSpace workSpace = workSpaceRepository.findById(workspaceId).orElseThrow();
        return buildResponse(workSpace,caller.role(),caller.available());
    }

    @Transactional
    public WorkSpaceResponse update(long workspaceId,String name,String description){
        var caller = access.require(workspaceId,Role.OWNER);
        WorkSpace workSpace = workSpaceRepository.findById(workspaceId).orElseThrow();
        workSpace.update(name,description);
        return buildResponse(workSpace,caller.role(),caller.available());
    }

    @Transactional
    public void delete(long id){
        access.require(id,Role.OWNER);
        // pehle events hatao phir tickets, user ka account dusre workspaces me bhi ho sakta hai
        ticketEventRepository.deleteByWorkspace(id);
        ticketRepository.deleteByWorkspace(id);
        categoryRepository.deleteByWorkspace(id);
        invitationRepository.deleteByWorkspace(id);
        memberRepository.deleteByWorkspace(id);
        workSpaceRepository.deleteById(id);
    }

    private WorkSpaceResponse buildResponse(WorkSpace workSpace,Role role,boolean available){
        return new WorkSpaceResponse(workSpace.getId(),workSpace.getName(),workSpace.getSlug(),workSpace.getDescription(),role,available);
    }

    private String buildSlug(String name){
        String base = name.toLowerCase().replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");
        if(base.isEmpty()) base = "workspace";

        String candidate = base.substring(0,Math.min(80,base.length()));
        while(workSpaceRepository.existsBySlug(candidate)){
            String suffix = UUID.randomUUID().toString().substring(0,8);
            // 80 me se 8 suffix ke aur 1 dash ke liye chhoda hai
            candidate = base.substring(0,Math.min(71,base.length())) + "-" + suffix;
        }
        return candidate;
    }
}
