package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.MatchResponse;
import com.backtoyou.service.MatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports/{reportId}/matches")
@RequiredArgsConstructor
public class MatchController {
    private final MatchingService matchingService;

    @GetMapping
    public List<MatchResponse> getMatches(@PathVariable Long reportId, @AuthenticationPrincipal User user) {
        return matchingService.findMatches(reportId, user);
    }
}