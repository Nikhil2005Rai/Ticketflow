package com.example.demo.controller;

import com.example.demo.service.WorkSpaceService;
import com.example.demo.dto.workspace.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
public class WorkSpaceController {

    private final WorkSpaceService workSpaceService;

    public WorkSpaceController(WorkSpaceService workSpaceService){
        this.workSpaceService=workSpaceService;
    }

    @GetMapping
    public List<WorkSpaceListResponse> list(){
        return workSpaceService.list();
    }

    @PostMapping
    public ResponseEntity<WorkSpaceResponse> create(@Valid @RequestBody WorkSpaceRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(workSpaceService.create(request.name(),request.description()));
    }

    @GetMapping("/{workspaceId}")
    public WorkSpaceResponse get(@PathVariable long workspaceId){
        return workSpaceService.get(workspaceId);
    }

    @PatchMapping("/{workspaceId}")
    public WorkSpaceResponse update(@PathVariable long workspaceId,@Valid @RequestBody UpdateWorkSpaceRequest request){
        return workSpaceService.update(workspaceId,request.name(),request.description());
    }

    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<Void> delete(@PathVariable long workspaceId){
        workSpaceService.delete(workspaceId);
        return ResponseEntity.noContent().build();
    }
}
