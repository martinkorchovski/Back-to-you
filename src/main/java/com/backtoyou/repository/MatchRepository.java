package com.backtoyou.repository;

import com.backtoyou.model.domain.Match;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Long> {
    boolean existsByLostReportIdAndFoundReportId(Long lostReportId, Long foundReportId);
}