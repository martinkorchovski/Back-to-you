package com.backtoyou.model.dto;

import com.backtoyou.service.matching.MatchScore;

public record MatchResponse(
        ReportResponse report,
        MatchScore score
) {
}