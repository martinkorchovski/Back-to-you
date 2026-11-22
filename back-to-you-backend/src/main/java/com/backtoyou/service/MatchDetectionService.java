package com.backtoyou.service;

import com.backtoyou.model.domain.Match;
import com.backtoyou.model.domain.NotificationType;
import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import com.backtoyou.repository.MatchRepository;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.service.matching.MatchScore;
import com.backtoyou.service.matching.MatchScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchDetectionService {
    private static final int NOTIFY_SCORE = 70;
    private static final int DATE_WINDOW_DAYS = 30;

    private final ReportRepository reportRepository;
    private final MatchRepository matchRepository;
    private final MatchScoreCalculator calculator;
    private final NotificationService notificationService;

    @Transactional
    public void detectFor(Report report) {
        ReportType oppositeType = report.getType() == ReportType.LOST ? ReportType.FOUND : ReportType.LOST;

        List<Report> candidates = reportRepository.findCandidates(
                oppositeType,
                ReportStatus.ACTIVE,
                report.getUser().getId(),
                report.getEventDate().minusDays(DATE_WINDOW_DAYS),
                report.getEventDate().plusDays(DATE_WINDOW_DAYS));

        for (Report candidate : candidates) {
            MatchScore score = calculator.calculate(report, candidate);
            if (score.total() < NOTIFY_SCORE) {
                continue;
            }

            Report lost = report.getType() == ReportType.LOST ? report : candidate;
            Report found = report.getType() == ReportType.FOUND ? report : candidate;

            if (matchRepository.existsByLostReportIdAndFoundReportId(lost.getId(), found.getId())) {
                continue;
            }

            Match match = new Match();
            match.setLostReport(lost);
            match.setFoundReport(found);
            match.setScore(score.total());
            matchRepository.save(match);

            notifyOwner(report, candidate, score.total());
            notifyOwner(candidate, report, score.total());
        }
    }

    private void notifyOwner(Report own, Report other, int score) {
        notificationService.notify(
                own.getUser(),
                NotificationType.POTENTIAL_MATCH,
                "Possible match (" + score + "/100) for your report \"" + own.getTitle() + "\": \"" + other.getTitle() + "\"",
                own.getId(),
                null);
    }
}