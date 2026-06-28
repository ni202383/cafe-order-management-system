package com.example.databasepractice.controller;

import com.example.databasepractice.api.ApiResponse;
import com.example.databasepractice.dto.DashboardStatsResponse;
import com.example.databasepractice.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardStatsResponse> dashboard() {
        return ApiResponse.ok(statsService.dashboard());
    }
}
