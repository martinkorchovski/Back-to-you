package com.backtoyou.repository;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {
    @Override
    @EntityGraph(attributePaths = {"category", "user"})
    Page<Report> findAll(Specification<Report> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "user"})
    @Query("""
            select r from Report r
            where r.type = :type
              and r.status = :status
              and r.user.id <> :userId
              and r.eventDate between :dateFrom and :dateTo
            """)
    List<Report> findCandidates(@Param("type") ReportType type,
                                @Param("status") ReportStatus status,
                                @Param("userId") Long userId,
                                @Param("dateFrom") LocalDate dateFrom,
                                @Param("dateTo") LocalDate dateTo);

    @EntityGraph(attributePaths = {"category", "user"})
    Page<Report> findByUserId(Long userId, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);

    @Query("select r.type, count(r) from Report r group by r.type")
    List<Object[]> countByType();

    @Query("select r.status, count(r) from Report r group by r.status")
    List<Object[]> countByStatus();
}