package com.backtoyou.model.dto;

import com.backtoyou.model.domain.ReportStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeReportStatusRequest(
        @NotNull(message = "Status is required (ACTIVE or RESOLVED)")
        ReportStatus status
) {
}