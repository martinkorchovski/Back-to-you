package com.backtoyou.service;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.MatchResponse;
import com.backtoyou.model.dto.ReportResponse;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.service.matching.MatchScore;
import com.backtoyou.service.matching.MatchScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private static final int MIN_SCORE = 50;
    private static final int MAX_RESULTS = 10;
    private static final int DATE_WINDOW_DAYS = 30;
    private final ReportRepository reportRepository;
    private final MatchScoreCalculator calculator;
    private final ReportMapper reportMapper;

    private record Scored(Report report, MatchScore score) {
    }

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

        List<Scored> best = candidates.stream()
                .map(candidate -> new Scored(candidate, calculator.calculate(report, candidate)))
                .filter(scored -> scored.score().total() >= MIN_SCORE)
                .sorted(Comparator.comparingInt((Scored scored) -> scored.score().total()).reversed())
                .limit(MAX_RESULTS)
                .toList();

        List<ReportResponse> responses = reportMapper.toResponses(best.stream().map(Scored::report).toList());

        return IntStream.range(0, best.size())
                .mapToObj(i -> new MatchResponse(responses.get(i), best.get(i).score()))
                .toList();
    }
}