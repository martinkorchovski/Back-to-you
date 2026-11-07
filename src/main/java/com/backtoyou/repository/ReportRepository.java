package com.backtoyou.repository;

import com.backtoyou.model.domain.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import com.backtoyou.model.domain.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReportRepository extends JpaRepository<Report, Long> {
    Page<Report> findByStatus(ReportStatus status, Pageable pageable);
}