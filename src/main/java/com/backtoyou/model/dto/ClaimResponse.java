package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Claim;
import com.backtoyou.model.domain.ClaimStatus;
import java.time.Instant;

public record ClaimResponse(
        Long id,
        Long reportId,
        String reportTitle,
        Long claimantId,
        String claimantFullName,
        String message,
        String privateProof,
        ClaimStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public static ClaimResponse from(Claim claim) {
        return new ClaimResponse(
                claim.getId(),
                claim.getReport().getId(),
                claim.getReport().getTitle(),
                claim.getClaimant().getId(),
                claim.getClaimant().getFullName(),
                claim.getMessage(),
                claim.getPrivateProof(),
                claim.getStatus(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}