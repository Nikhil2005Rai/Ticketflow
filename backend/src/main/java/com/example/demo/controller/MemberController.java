package com.example.demo.controller;

import com.example.demo.service.MemberService;
import com.example.demo.dto.member.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService){
        this.memberService=memberService;
    }

    @GetMapping
    public List<MemberResponse> list(@PathVariable long workspaceId,@RequestParam(defaultValue = "false") boolean assignable){
        return memberService.list(workspaceId,assignable);
    }

    @GetMapping("/me")
    public MemberMeResponse me(@PathVariable long workspaceId){
        return memberService.me(workspaceId);
    }

    @PatchMapping("/me/availability")
    public ResponseEntity<Void> availability(@PathVariable long workspaceId,@Valid @RequestBody AvailabilityRequest request){
        memberService.availability(workspaceId,request.available());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/role")
    public MemberResponse changeRole(@PathVariable long workspaceId,@PathVariable long id,@Valid @RequestBody RoleRequest request){
        return memberService.changeRole(workspaceId,id,request.requestedRole());
    }

    @PatchMapping("/{id}/active")
    public MemberResponse setActive(@PathVariable long workspaceId,@PathVariable long id,@Valid @RequestBody ActiveRequest request){
        return memberService.setActive(workspaceId,id,request.active());
    }
}
