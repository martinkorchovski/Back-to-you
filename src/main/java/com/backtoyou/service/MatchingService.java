package com.backtoyou.service;

import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.MatchResponse;
import com.backtoyou.model.dto.ReportResponse;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.service.matching.MatchScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private static final int MIN_SCORE = 50;
    private static final int MAX_RESULTS = 10;
    private static final int DATE_WINDOW_DAYS = 30;

    private final ReportRepository reportRepository;
    private final MatchScoreCalculator calculator;

    @Transactional(readOnly = true)
    public List<MatchResponse> findMatches(Long reportId, User user) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));

        if (!report.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You can only view matches for your own reports");
        }

        if (report.getStatus() != ReportStatus.ACTIVE) {
            return List.of();
        }

        ReportType oppositeType = report.getType() == ReportType.LOST ? ReportType.FOUND : ReportType.LOST;

        List<Report> candidates = reportRepository.findCandidates(
                oppositeType,
                ReportStatus.ACTIVE,
                user.getId(),
                report.getEventDate().minusDays(DATE_WINDOW_DAYS),
                report.getEventDate().plusDays(DATE_WINDOW_DAYS)
        );

        return candidates.stream()
                .map(candidate -> new MatchResponse(
                        ReportResponse.from(candidate),
                        calculator.calculate(report, candidate)))
                .filter(match -> match.score().total() >= MIN_SCORE)
                .sorted(Comparator.comparingInt((MatchResponse match) -> match.score().total()).reversed())
                .limit(MAX_RESULTS)
                .toList();
    }
}