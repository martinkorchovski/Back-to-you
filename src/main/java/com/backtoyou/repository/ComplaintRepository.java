package com.backtoyou.repository;

import com.backtoyou.model.domain.Complaint;
import com.backtoyou.model.domain.ComplaintStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    boolean existsByReportIdAndReporterIdAndStatus(Long reportId, Long reporterId, ComplaintStatus status);

    @EntityGraph(attributePaths = {"report", "reporter", "handledBy"})
    Page<Complaint> findByStatus(ComplaintStatus status, Pageable pageable);

    List<Complaint> findByReportIdAndStatus(Long reportId, ComplaintStatus status);

    long countByStatus(ComplaintStatus status);
}