package com.backtoyou.service.matching;

public record MatchScore(
        int total,
        int category,
        int location,
        int date,
        int title,
        int description
) {
}