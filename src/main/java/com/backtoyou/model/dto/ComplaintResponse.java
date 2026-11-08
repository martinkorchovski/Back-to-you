package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Complaint;
import com.backtoyou.model.domain.ComplaintReason;
import com.backtoyou.model.domain.ComplaintStatus;
import java.time.Instant;

public record ComplaintResponse(
        Long id,
        Long reportId,
        String reportTitle,
        Long reporterId,
        String reporterFullName,
        ComplaintReason reason,
        String details,
        ComplaintStatus status,
        Long handledById,
        Instant handledAt,
        Instant createdAt
) {
    public static ComplaintResponse from(Complaint complaint) {
        return new ComplaintResponse(
                complaint.getId(),
                complaint.getReport().getId(),
                complaint.getReport().getTitle(),
                complaint.getReporter().getId(),
                complaint.getReporter().getFullName(),
                complaint.getReason(),
                complaint.getDetails(),
                complaint.getStatus(),
                complaint.getHandledBy() != null ? complaint.getHandledBy().getId() : null,
                complaint.getHandledAt(),
                complaint.getCreatedAt()
        );
    }
}