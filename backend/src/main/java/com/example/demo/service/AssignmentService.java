package com.example.demo.service;

import com.example.demo.entity.Member;
import com.example.demo.entity.Ticket;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.AgentQueries;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.TicketRepository;
import com.example.demo.security.AccessControl;
import com.example.demo.dto.ticket.TicketDetail;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AssignmentService {

    private final MemberRepository memberRepository;
    private final TicketRepository ticketRepository;
    private final TicketService ticketService;
    private final TicketEvents events;
    private final AgentQueries agents;
    private final AccessControl access;

    public AssignmentService(MemberRepository memberRepository,TicketRepository ticketRepository,TicketService ticketService,TicketEvents events,AgentQueries agents,AccessControl access){
        this.memberRepository=memberRepository;
        this.ticketRepository=ticketRepository;
        this.ticketService=ticketService;
        this.events=events;
        this.agents=agents;
        this.access=access;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TicketDetail apply(long workspaceId,long id,String action,Long memberId,String reason){
        var caller = access.require(workspaceId,Role.OWNER,Role.ADMIN);
        boolean assign = action.equals("assign") || action.equals("reassign");
        boolean removePrevious = action.equals("unassign") || action.equals("reassign");
        if(assign && memberId==null) throw ApiException.invalidField("memberId","Choose an agent.");
        if(removePrevious) reason = TicketService.requiredReason(reason);

        Ticket ticket = ticketRepository.require(caller,id,true);
        String next = TicketStateMachine.transition(ticket.getStatus(),action).orElseThrow(ApiException::invalidTransition);

        Long prevAssigneeId = ticket.getAssignee()==null ? null : ticket.getAssignee().getId();
        Member agent = null;
        if(assign){
            if(memberId.equals(prevAssigneeId)){
                throw new ApiException(HttpStatus.CONFLICT,"AGENT_NOT_ELIGIBLE","Choose a different agent.");
            }
            agent = requireAgent(workspaceId,memberId);
        }

        ticket.assign(agent,next);
        ticketRepository.flush();

        if(removePrevious){
            events.append(caller,id,"UNASSIGNED",Map.of("reason",reason,"previousAssigneeMemberId",prevAssigneeId));
        }
        if(assign){
            events.append(caller,id,"ASSIGNED",Map.of("assigneeMemberId",memberId));
        }
        return ticketService.buildDetail(ticket,true);
    }

    private Member requireAgent(long workspaceId,long memberId){
        Member agent = memberRepository.findForAssignmentByWorkspaceIdAndId(workspaceId,memberId)
                .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND","Member not found."));
        if(!agent.isActive() || agent.getRole()!=Role.AGENT){
            throw new ApiException(HttpStatus.CONFLICT,"AGENT_NOT_ELIGIBLE","Choose an active agent in this workspace.");
        }
        if(!agent.isAvailable()){
            throw new ApiException(HttpStatus.CONFLICT,"AGENT_UNAVAILABLE","This agent is unavailable.");
        }
        if(agents.busy(agent.getUser().getId())) throw ApiException.agentBusy();
        return agent;
    }
}
