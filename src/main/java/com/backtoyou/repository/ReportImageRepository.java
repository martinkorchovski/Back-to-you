package com.backtoyou.repository;

import com.backtoyou.model.domain.ReportImage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReportImageRepository extends JpaRepository<ReportImage, Long> {
    List<ReportImage> findByReportIdOrderByCreatedAtAsc(Long reportId);

    long countByReportId(Long reportId);

    Optional<ReportImage> findByIdAndReportId(Long id, Long reportId);

    @EntityGraph(attributePaths = {"report"})
    Optional<ReportImage> findByFileName(String fileName);

    @Query("""
        select i.report.id, i.fileName
        from ReportImage i
        where i.report.id in :reportIds
        order by i.createdAt asc, i.id asc
        """)
    List<Object[]> findFileNamesByReportIds(@Param("reportIds") Collection<Long> reportIds);
}