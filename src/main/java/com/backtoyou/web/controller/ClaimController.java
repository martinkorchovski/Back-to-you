package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ClaimResponse;
import com.backtoyou.model.dto.CreateClaimRequest;
import com.backtoyou.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClaimController {
    private final ClaimService claimService;

    @PostMapping("/reports/{reportId}/claims")
    public ResponseEntity<ClaimResponse> create(@PathVariable Long reportId, @Valid @RequestBody CreateClaimRequest request, @AuthenticationPrincipal User user) {
        ClaimResponse response = claimService.create(reportId, request, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/claims/sent")
    public List<ClaimResponse> sent(@AuthenticationPrincipal User user) {
        return claimService.findSent(user);
    }

    @GetMapping("/claims/received")
    public List<ClaimResponse> received(@AuthenticationPrincipal User user) {
        return claimService.findReceived(user);
    }

    @PatchMapping("/claims/{id}/accept")
    public ClaimResponse accept(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return claimService.accept(id, user);
    }

    @PatchMapping("/claims/{id}/reject")
    public ClaimResponse reject(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return claimService.reject(id, user);
    }

    @PatchMapping("/claims/{id}/complete")
    public ClaimResponse complete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return claimService.complete(id, user);
    }
}