package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import com.backtoyou.model.domain.User;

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
        String userProfilePictureUrl,
        String coverImageUrl,
        int imageCount,
        Instant createdAt,
        Instant updatedAt
) {

    public static ReportResponse from(Report report, String coverImageUrl, int imageCount) {
        User author = report.getUser();
        String avatarUrl = author.getProfilePictureFile() == null ? null : "/api/avatars/" + author.getProfilePictureFile();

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
                author.getId(),
                author.getFullName(),
                avatarUrl,
                coverImageUrl,
                imageCount,
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}