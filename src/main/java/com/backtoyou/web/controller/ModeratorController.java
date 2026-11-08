package com.backtoyou.web.controller;

import com.backtoyou.model.domain.ComplaintStatus;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ComplaintResponse;
import com.backtoyou.service.ModerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/moderator")
@RequiredArgsConstructor
public class ModeratorController {

    private final ModerationService moderationService;

    @GetMapping("/complaints")
    public Page<ComplaintResponse> complaints(@RequestParam(defaultValue = "OPEN") ComplaintStatus status, @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        return moderationService.findComplaints(status, pageable);
    }

    @PatchMapping("/complaints/{id}/remove-report")
    public ComplaintResponse removeReport(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return moderationService.removeReport(id, user);
    }

    @PatchMapping("/complaints/{id}/dismiss")
    public ComplaintResponse dismiss(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return moderationService.dismiss(id, user);
    }
}