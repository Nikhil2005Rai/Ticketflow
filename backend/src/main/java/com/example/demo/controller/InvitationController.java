package com.example.demo.controller;

import com.example.demo.service.InvitationService;
import com.example.demo.dto.invitation.*;
import com.example.demo.dto.member.RoleRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService){
        this.invitationService=invitationService;
    }

    @PostMapping("/workspaces/{workspaceId}/invitations")
    public ResponseEntity<InvitationCreatedResponse> create(@PathVariable long workspaceId,@Valid @RequestBody RoleRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationService.create(workspaceId,request.requestedRole()));
    }

    @GetMapping("/workspaces/{workspaceId}/invitations")
    public List<InvitationResponse> list(@PathVariable long workspaceId){
        return invitationService.list(workspaceId);
    }

    @PostMapping("/workspaces/{workspaceId}/invitations/{id}/revoke")
    public ResponseEntity<Void> revoke(@PathVariable long workspaceId,@PathVariable long id){
        invitationService.revoke(workspaceId,id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/invitations/preview")
    public InvitationPreviewResponse preview(@Valid @RequestBody TokenRequest request){
        return invitationService.preview(request.token());
    }

    @PostMapping("/invitations/accept")
    public JoinedResponse accept(@Valid @RequestBody TokenRequest request){
        return invitationService.accept(request.token());
    }
}
