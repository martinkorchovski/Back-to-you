package com.backtoyou.model.dto;

import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public record ReportSearchRequest(
        ReportType type,
        Long categoryId,
        String city,
        String keyword,
        ReportStatus status,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        Long userId
) {
}