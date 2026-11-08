package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ComplaintResponse;
import com.backtoyou.model.dto.CreateComplaintRequest;
import com.backtoyou.service.ComplaintService;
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

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ComplaintController {
    private final ComplaintService complaintService;

    @PostMapping("/reports/{reportId}/complaints")
    public ResponseEntity<ComplaintResponse> create(@PathVariable Long reportId, @Valid @RequestBody CreateComplaintRequest request, @AuthenticationPrincipal User user) {
        ComplaintResponse response = complaintService.create(reportId, request, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}