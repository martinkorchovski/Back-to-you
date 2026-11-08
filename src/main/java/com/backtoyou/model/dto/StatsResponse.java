package com.backtoyou.model.dto;

import java.util.Map;

public record StatsResponse(
        long totalUsers,
        Map<String, Long> usersByRole,
        long totalReports,
        Map<String, Long> reportsByType,
        Map<String, Long> reportsByStatus,
        long resolvedReports,
        double resolutionRatePercent,
        long totalClaims,
        Map<String, Long> claimsByStatus,
        long openComplaints,
        long totalComplaints
) {
}