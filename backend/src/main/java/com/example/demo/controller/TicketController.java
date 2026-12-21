package com.example.demo.controller;

import com.example.demo.service.TicketService;
import com.example.demo.dto.PageResponse;
import com.example.demo.dto.ticket.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService){
        this.ticketService=ticketService;
    }

    @GetMapping
    public PageResponse<TicketSummary> list(@PathVariable long workspaceId,@Valid @ParameterObject @ModelAttribute TicketFilter filter){
        return ticketService.list(workspaceId,filter);
    }

    @PostMapping
    public ResponseEntity<TicketDetail> create(@PathVariable long workspaceId,@Valid @RequestBody TicketRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.create(workspaceId,request));
    }

    @GetMapping("/{id}")
    public TicketDetail get(@PathVariable long workspaceId,@PathVariable long id){
        return ticketService.get(workspaceId,id);
    }

    @PatchMapping("/{id}")
    public TicketDetail update(@PathVariable long workspaceId,@PathVariable long id,@RequestBody TicketPatch patch){
        return ticketService.update(workspaceId,id,patch);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long workspaceId,@PathVariable long id){
        ticketService.delete(workspaceId,id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<TicketEventResponse> comment(@PathVariable long workspaceId,@PathVariable long id,@Valid @RequestBody CommentRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.comment(workspaceId,id,request.body()));
    }

    @GetMapping("/{id}/events")
    public PageResponse<TicketEventResponse> events(@PathVariable long workspaceId,@PathVariable long id,
                                                    @RequestParam(defaultValue = "0") @Min(0) int page,
                                                    @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size){
        return ticketService.listEvents(workspaceId,id,page,size);
    }
}
