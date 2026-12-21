package com.example.demo.service;

import com.example.demo.entity.Category;
import com.example.demo.entity.Member;
import com.example.demo.entity.Ticket;
import com.example.demo.enums.Role;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.MemberRepository;
import com.example.demo.repository.TicketRepository;
import com.example.demo.security.AccessControl;
import com.example.demo.security.MemberContext;
import com.example.demo.dto.PageResponse;
import com.example.demo.dto.ticket.*;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class TicketService {

    private final AccessControl access;
    private final CategoryService categoryService;
    private final TicketRepository ticketRepository;
    private final MemberRepository memberRepository;
    private final TicketEvents events;
    private final Validator validator;

    public TicketService(AccessControl access,CategoryService categoryService,TicketRepository ticketRepository,MemberRepository memberRepository,TicketEvents events,Validator validator){
        this.access=access;
        this.categoryService=categoryService;
        this.ticketRepository=ticketRepository;
        this.memberRepository=memberRepository;
        this.events=events;
        this.validator=validator;
    }

    public PageResponse<TicketSummary> list(long workspaceId,TicketFilter filter){
        MemberContext caller = access.require(workspaceId);
        boolean agent = caller.role()==Role.AGENT;
        if(agent && filter.view().equals("queue")){
            throw ApiException.forbidden("Only owners and admins can view the queue.");
        }
        // filter aur list dono me same time lo warna beech me ticket overdue ho sakta hai
        Instant now = Instant.now();
        Long agentId = agent || filter.view().equals("mine") ? caller.memberId() : null;

        var page = ticketRepository.search(workspaceId,agentId,filter,filter.searchId(),now,filter.pagination());
        var tickets = page.stream().map(t -> buildSummary(t,now)).toList();
        return PageResponse.of(tickets,filter.page(),filter.size(),page.getTotalElements());
    }

    public TicketDetail get(long workspaceId,long id){
        MemberContext caller = access.require(workspaceId);
        Ticket ticket = ticketRepository.require(caller,id,false);
        return buildDetail(ticket,caller.role()!=Role.AGENT);
    }

    @Transactional
    public TicketDetail create(long workspaceId,TicketRequest request){
        MemberContext caller = access.require(workspaceId,Role.OWNER,Role.ADMIN);

        validate(request);
        Category category = categoryService.requireActive(workspaceId,request.categoryId());
        Member creator = memberRepository.getReferenceById(caller.memberId());
        Ticket ticket = ticketRepository.save(new Ticket(workspaceId,creator,category,request));
        events.append(caller,ticket.getId(),"CREATED",Map.of());
        return buildDetail(ticket,true);
    }

    @Transactional
    public TicketDetail update(long workspaceId,long id,TicketPatch patch){
        MemberContext caller = access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Ticket ticket = requireWritable(caller,id,"Closed tickets cannot be edited.");

        TicketRequest request = patch.applyTo(ticket);
        validate(request);
        List<String> changedFields = changes(ticket,request);
        if(changedFields.isEmpty()) return buildDetail(ticket,true);

        // purani category inactive ho sakti hai, sirf nayi select karne pe check karo
        Category category = changedFields.contains("categoryId")
                ? categoryService.requireActive(workspaceId,request.categoryId())
                : ticket.getCategory();
        ticket.edit(category,request);
        events.append(caller,id,"UPDATED",Map.of("changed",changedFields));
        return buildDetail(ticket,true);
    }

    @Transactional
    public void delete(long workspaceId,long id){
        var caller = access.require(workspaceId,Role.OWNER,Role.ADMIN);
        Ticket ticket = ticketRepository.require(caller,id,true);
        events.deleteForTicket(workspaceId,id);
        ticketRepository.delete(ticket);
    }

    @Transactional
    public TicketEventResponse comment(long workspaceId,long id,String body){
        MemberContext caller = access.require(workspaceId);
        requireWritable(caller,id,"Closed tickets cannot be commented on.");
        return events.comment(caller,id,body.strip());
    }

    public PageResponse<TicketEventResponse> listEvents(long workspaceId,long id,int page,int size){
        var caller = access.require(workspaceId);
        ticketRepository.require(caller,id,false);
        return events.list(workspaceId,id,page,size);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TicketDetail transition(long workspaceId,long id,String action,String reason,String summary){
        MemberContext caller = access.require(workspaceId);
        boolean manager = caller.role()!=Role.AGENT;
        Ticket ticket = ticketRepository.require(caller,id,true);
        if(TicketStateMachine.requiresOtherRole(manager,action)){
            throw ApiException.forbidden("You cannot perform this action.");
        }
        String next = TicketStateMachine.transition(ticket.getStatus(),action).orElseThrow(ApiException::invalidTransition);

        // decline karne pe status OPEN hota hai par timeline me DECLINED dikhana hai
        String event = next;
        Map<String,String> payload = Map.of();
        switch(action){
            case "decline" -> {
                event = "DECLINED";
                payload = Map.of("reason",requiredReason(reason));
            }
            case "hold" -> {
                event = "HELD";
                payload = Map.of("reason",requiredReason(reason));
            }
            case "reopen" -> {
                event = "REOPENED";
                payload = Map.of("reason",requiredReason(reason));
            }
            case "start" -> event = "STARTED";
            case "resume" -> event = "RESUMED";
            case "resolve" -> {
                summary = requiredSummary(summary);
                payload = Map.of("summary",summary);
            }
        }

        ticket.transition(action,next,summary);
        events.append(caller,id,event,payload);
        return buildDetail(ticket,manager);
    }

    public static String requiredReason(String reason){
        if(reason==null || reason.isBlank()) throw ApiException.invalidField("reason","Enter a reason.");
        return reason.strip();
    }

    private String requiredSummary(String summary){
        if(summary==null || summary.isBlank()){
            throw ApiException.invalidField("resolutionSummary","Enter a resolution summary.");
        }
        return summary.strip();
    }

    private Ticket requireWritable(MemberContext caller,long id,String closedMessage){
        Ticket ticket = ticketRepository.require(caller,id,true);
        if(ticket.getStatus().equals("CLOSED")){
            throw new ApiException(HttpStatus.CONFLICT,"TICKET_CLOSED",closedMessage);
        }
        return ticket;
    }

    private void validate(TicketRequest request){
        Map<String,String> errors = new LinkedHashMap<>();
        for(var violation : validator.validate(request)){
            errors.putIfAbsent(violation.getPropertyPath().toString(),violation.getMessage());
        }
        if(request.dueAt()!=null){
            int year = request.dueAt().atZone(ZoneOffset.UTC).getYear();
            if(year<1000 || year>9999) errors.put("dueAt","Choose a year from 1000 through 9999.");
        }
        if(!errors.isEmpty()) throw ApiException.validation(errors);
    }

    private List<String> changes(Ticket before,TicketRequest after){
        List<String> changed = new ArrayList<>();
        if(!before.getTitle().equals(after.title())) changed.add("title");
        if(!before.getDescription().equals(after.description())) changed.add("description");
        if(!after.categoryId().equals(before.getCategory().getId())) changed.add("categoryId");
        if(!before.getPriority().equals(after.priority())) changed.add("priority");
        if(!before.getCustomerName().equals(after.customerName())) changed.add("customerName");
        if(!Objects.equals(before.getCustomerEmail(),after.customerEmail())) changed.add("customerEmail");
        if(!Objects.equals(before.getDueAt(),after.dueAt())) changed.add("dueAt");
        return changed;
    }

    private TicketSummary buildSummary(Ticket ticket,Instant now){
        boolean overdue = ticket.getDueAt()!=null && ticket.getDueAt().isBefore(now)
                && !ticket.getStatus().equals("RESOLVED") && !ticket.getStatus().equals("CLOSED");
        Category c = ticket.getCategory();
        var category = new TicketCategory(c.getId(),c.getName(),c.getColor());
        return new TicketSummary(ticket.getId(),ticket.getTitle(),ticket.getStatus(),ticket.getPriority(),category,ticket.getCustomerName(),
                TicketPerson.of(ticket.getAssignee()),ticket.getDueAt(),overdue,ticket.getCreatedAt(),ticket.getUpdatedAt());
    }

    public TicketDetail buildDetail(Ticket ticket,boolean manager){
        return new TicketDetail(buildSummary(ticket,Instant.now()),ticket.getDescription(),ticket.getCustomerEmail(),TicketPerson.of(ticket.getCreator()),
                ticket.getAssignedAt(),ticket.getAcceptedAt(),ticket.getStartedAt(),ticket.getResolvedAt(),ticket.getClosedAt(),ticket.getResolutionSummary(),
                TicketStateMachine.allowedActions(ticket.getStatus(),manager));
    }
}
