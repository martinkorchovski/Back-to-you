package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ReportImageResponse;
import com.backtoyou.service.ReportImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportImageController {
    private final ReportImageService reportImageService;

    @PostMapping(value = "/reports/{reportId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportImageResponse> upload(@PathVariable Long reportId, @RequestPart("file") MultipartFile file, @AuthenticationPrincipal User user) {
        ReportImageResponse response = reportImageService.upload(reportId, file, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/reports/{reportId}/images")
    public List<ReportImageResponse> list(@PathVariable Long reportId, @AuthenticationPrincipal User user) {
        return reportImageService.findByReport(reportId, user);
    }

    @DeleteMapping("/reports/{reportId}/images/{imageId}")
    public ResponseEntity<Void> delete(@PathVariable Long reportId, @PathVariable Long imageId, @AuthenticationPrincipal User user) {
        reportImageService.delete(reportId, imageId, user);

        return ResponseEntity.noContent().build();
    }
}