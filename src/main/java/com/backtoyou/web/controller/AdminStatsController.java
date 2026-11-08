package com.backtoyou.web.controller;

import com.backtoyou.model.dto.StatsResponse;
import com.backtoyou.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {
    private final StatsService statsService;

    @GetMapping
    public StatsResponse stats() {
        return statsService.getStats();
    }
}