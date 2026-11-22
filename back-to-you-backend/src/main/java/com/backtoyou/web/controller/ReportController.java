package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.*;
import com.backtoyou.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<ReportResponse> create(@Valid @RequestBody CreateReportRequest request, @AuthenticationPrincipal User user) {
        ReportResponse response = reportService.create(request, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ReportResponse getById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return reportService.findById(id, user);
    }

    @GetMapping
    public Page<ReportResponse> search(ReportSearchRequest filter, @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reportService.search(filter, pageable);
    }

    @PutMapping("/{id}")
    public ReportResponse update(@PathVariable Long id, @Valid @RequestBody UpdateReportRequest request, @AuthenticationPrincipal User user) {
        return reportService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        reportService.delete(id, user);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ReportResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeReportStatusRequest request, @AuthenticationPrincipal User user) {
        return reportService.changeStatus(id, request.status(), user);
    }
}