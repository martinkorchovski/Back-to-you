package com.backtoyou.repository;

import com.backtoyou.model.domain.Claim;
import com.backtoyou.model.domain.ClaimStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @EntityGraph(attributePaths = {"report", "report.user", "claimant"})
    @Query("select c from Claim c where c.claimant.id = :userId or c.report.user.id = :userId")
    List<Claim> findAllByParticipant(@Param("userId") Long userId);

    @Query("select c.status, count(c) from Claim c group by c.status")
    List<Object[]> countByStatus();
}