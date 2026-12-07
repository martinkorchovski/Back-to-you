package com.backtoyou.repository.specification;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.dto.ReportSearchRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public final class ReportSpecifications {

    private ReportSpecifications() {
    }

    public static Specification<Report> fromFilter(ReportSearchRequest filter, ReportStatus status) {
        List<Specification<Report>> specs = new ArrayList<>();

        if (status != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("status"), status));
        } else {
            specs.add((root, query, cb) -> cb.notEqual(root.get("status"), ReportStatus.REMOVED));
        }

        if (filter.userId() != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("user").get("id"), filter.userId()));
        }

        if (filter.type() != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("type"), filter.type()));
        }

        if (filter.categoryId() != null) {
            specs.add((root, query, cb) ->cb.equal(root.get("category").get("id"), filter.categoryId()));
        }

        if (StringUtils.hasText(filter.city())) {
            String city = filter.city().trim().toLowerCase();
            specs.add((root, query, cb) -> cb.equal(cb.lower(root.<String>get("city")), city));
        }

        if (StringUtils.hasText(filter.keyword())) {
            String pattern = "%" + escapeLike(filter.keyword().trim().toLowerCase()) + "%";
            specs.add((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                    cb.like(cb.lower(root.<String>get("description")), pattern, '\\'),
                    cb.like(cb.lower(root.<String>get("location")), pattern, '\\')
            ));
        }

        if (filter.dateFrom() != null) {
            specs.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("eventDate"), filter.dateFrom()));
        }

        if (filter.dateTo() != null) {
            specs.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("eventDate"), filter.dateTo()));
        }

        return Specification.allOf(specs);
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}