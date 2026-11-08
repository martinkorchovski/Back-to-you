package com.backtoyou.model.dto;

import com.backtoyou.model.domain.ReportImage;

import java.time.Instant;

public record ReportImageResponse(
        Long id,
        Long reportId,
        String url,
        String contentType,
        long sizeBytes,
        Instant createdAt
) {
    public static ReportImageResponse from(ReportImage image) {
        return new ReportImageResponse(
                image.getId(),
                image.getReport().getId(),
                "/api/images/" + image.getFileName(),
                image.getContentType(),
                image.getSizeBytes(),
                image.getCreatedAt()
        );
    }
}