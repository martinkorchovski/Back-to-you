package com.backtoyou.repository;

import com.backtoyou.model.domain.Complaint;
import com.backtoyou.model.domain.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    boolean existsByReportIdAndReporterIdAndStatus(Long reportId, Long reporterId, ComplaintStatus status);
}