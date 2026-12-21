package com.example.demo.controller;

import com.example.demo.service.AssignmentService;
import com.example.demo.service.TicketService;
import com.example.demo.dto.ticket.ActionRequest;
import com.example.demo.dto.ticket.TicketDetail;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/tickets/{id}/actions")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final TicketService ticketService;

    public AssignmentController(AssignmentService assignmentService,TicketService ticketService){
        this.assignmentService=assignmentService;
        this.ticketService=ticketService;
    }

    @PostMapping("/{action}")
    public TicketDetail action(@PathVariable long workspaceId,@PathVariable long id,@PathVariable String action,
                               @Valid @RequestBody(required = false) ActionRequest request){
        ActionRequest input = request==null ? new ActionRequest(null,null,null) : request;
        return switch(action){
            case "assign","unassign","reassign" -> assignmentService.apply(workspaceId,id,action,input.memberId(),input.reason());
            default -> ticketService.transition(workspaceId,id,action,input.reason(),input.resolutionSummary());
        };
    }
}
