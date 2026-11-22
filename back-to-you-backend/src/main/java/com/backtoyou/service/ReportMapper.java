package com.backtoyou.service;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.dto.ReportResponse;
import com.backtoyou.repository.ReportImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ReportMapper {
    private final ReportImageRepository imageRepository;

    public ReportResponse toResponse(Report report) {
        return toResponses(List.of(report)).get(0);
    }

    public Page<ReportResponse> toPage(Page<Report> page) {
        List<ReportResponse> content = toResponses(page.getContent());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    public List<ReportResponse> toResponses(List<Report> reports) {
        if (reports.isEmpty()) {
            return List.of();
        }

        List<Long> ids = reports.stream().map(Report::getId).toList();

        Map<Long, String> covers = new HashMap<>();
        Map<Long, Integer> counts = new HashMap<>();

        for (Object[] row : imageRepository.findFileNamesByReportIds(ids)) {
            Long reportId = (Long) row[0];
            String fileName = (String) row[1];
            covers.putIfAbsent(reportId, "/api/images/" + fileName);
            counts.merge(reportId, 1, Integer::sum);
        }

        return reports.stream()
                .map(report -> ReportResponse.from(report, covers.get(report.getId()), counts.getOrDefault(report.getId(), 0)))
                .toList();
    }
}