package com.backtoyou.repository;

import com.backtoyou.model.domain.Claim;
import com.backtoyou.model.domain.ClaimStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    boolean existsByReportIdAndClaimantIdAndStatusIn(Long reportId, Long claimantId, Collection<ClaimStatus> statuses);

    @EntityGraph(attributePaths = {"report", "report.category", "report.user", "claimant"})
    List<Claim> findByClaimantIdOrderByCreatedAtDesc(Long claimantId);

    @EntityGraph(attributePaths = {"report", "report.category", "report.user", "claimant"})
    List<Claim> findByReportUserIdOrderByCreatedAtDesc(Long ownerId);

    boolean existsByReportIdAndStatus(Long reportId, ClaimStatus status);

    List<Claim> findByReportIdAndStatus(Long reportId, ClaimStatus status);
}