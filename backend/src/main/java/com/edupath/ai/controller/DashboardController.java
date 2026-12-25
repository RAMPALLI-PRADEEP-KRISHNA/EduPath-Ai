package com.edupath.ai.controller;

import com.edupath.ai.dto.dashboard.DashboardResponse;
import com.edupath.ai.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard() {

        DashboardResponse dashboard =
                dashboardService.getDashboard();

        return ResponseEntity.ok(dashboard);
    }
}

