package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;

import java.time.Instant;
import java.time.LocalDate;

public record ReportResponse(
        Long id,
        ReportType type,
        String title,
        String description,
        CategoryResponse category,
        String city,
        String location,
        LocalDate eventDate,
        ReportStatus status,
        Long userId,
        String userFullName,
        Instant createdAt,
        Instant updatedAt
) {

    public static ReportResponse from(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getType(),
                report.getTitle(),
                report.getDescription(),
                CategoryResponse.from(report.getCategory()),
                report.getCity(),
                report.getLocation(),
                report.getEventDate(),
                report.getStatus(),
                report.getUser().getId(),
                report.getUser().getFullName(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}