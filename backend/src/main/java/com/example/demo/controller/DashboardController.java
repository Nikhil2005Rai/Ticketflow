package com.example.demo.controller;

import com.example.demo.service.DashboardService;
import com.example.demo.dto.dashboard.DashboardResponse;
import org.springframework.web.bind.annotation.*;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService){
        this.dashboardService=dashboardService;
    }

    @GetMapping("/api/workspaces/{workspaceId}/dashboard")
    public DashboardResponse get(@PathVariable long workspaceId){
        return dashboardService.get(workspaceId);
    }
}
