package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ReportImageResponse;
import com.backtoyou.service.ReportImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportImageController {
    private final ReportImageService reportImageService;

    @PostMapping(value = "/reports/{reportId}/images",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportImageResponse> upload(@PathVariable Long reportId, @RequestPart("file") MultipartFile file, @AuthenticationPrincipal User user) {
        ReportImageResponse response = reportImageService.upload(reportId, file, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}