package com.example.demo.service;

import com.example.demo.entity.Member;
import com.example.demo.entity.TicketEvent;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.TicketEventRepository;
import com.example.demo.security.MemberContext;
import com.example.demo.dto.PageResponse;
import com.example.demo.dto.ticket.TicketEventResponse;
import com.example.demo.dto.ticket.TicketPerson;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TicketEvents {

    private final TicketEventRepository ticketEventRepository;
    private final MemberRepository memberRepository;

    public TicketEvents(TicketEventRepository ticketEventRepository,MemberRepository memberRepository){
        this.ticketEventRepository=ticketEventRepository;
        this.memberRepository=memberRepository;
    }

    public TicketEvent append(MemberContext caller,long id,String type,Map<String,?> payload){
        Member actor = memberRepository.getReferenceById(caller.memberId());
        return ticketEventRepository.save(new TicketEvent(caller.workspaceId(),id,actor,type,payload));
    }

    public void deleteForTicket(long workspaceId,long ticketId){
        ticketEventRepository.deleteForTicket(workspaceId,ticketId);
    }

    public TicketEventResponse comment(MemberContext caller,long id,String body){
        TicketEvent event = append(caller,id,"COMMENT_ADDED",Map.of("body",body));
        return buildResponse(event,null,null);
    }

    public PageResponse<TicketEventResponse> list(long workspaceId,long id,int page,int size){
        var result = ticketEventRepository.timeline(workspaceId,id,PageRequest.of(page,size));
        var names = assigneeNames(workspaceId,result);

        List<TicketEventResponse> items = new ArrayList<>();
        for(TicketEvent event : result){
            String assigneeName = names.get(event.memberId("assigneeMemberId"));
            String oldName = names.get(event.memberId("previousAssigneeMemberId"));
            items.add(buildResponse(event,assigneeName,oldName));
        }
        return PageResponse.of(items,page,size,result.getTotalElements());
    }

    // har event ke liye alag query nahi chahiye, inactive members ke naam bhi yahin le lo
    private Map<Long,String> assigneeNames(long workspaceId,Iterable<TicketEvent> page){
        Set<Long> ids = new HashSet<>();
        for(TicketEvent event : page){
            Long assignedTo = event.memberId("assigneeMemberId");
            Long previousId = event.memberId("previousAssigneeMemberId");
            if(assignedTo!=null) ids.add(assignedTo);
            if(previousId!=null) ids.add(previousId);
        }

        Map<Long,String> names = new HashMap<>();
        if(ids.isEmpty()) return names;
        for(Member member : memberRepository.membersById(workspaceId,ids)){
            names.put(member.getId(),member.getUser().getName());
        }
        return names;
    }

    private TicketEventResponse buildResponse(TicketEvent event,String assigned,String previous){
        return new TicketEventResponse(event.getId(),event.getEventType(),event.getPayload(),TicketPerson.of(event.getActor()),
                assigned,previous,event.getCreatedAt());
    }
}
