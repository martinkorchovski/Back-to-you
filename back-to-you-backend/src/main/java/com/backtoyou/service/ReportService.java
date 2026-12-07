package com.backtoyou.service;

import com.backtoyou.model.domain.*;
import com.backtoyou.model.dto.ReportSearchRequest;
import com.backtoyou.model.dto.UpdateReportRequest;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.model.dto.CreateReportRequest;
import com.backtoyou.model.dto.ReportResponse;
import com.backtoyou.repository.CategoryRepository;
import com.backtoyou.repository.ClaimRepository;
import com.backtoyou.repository.ReportImageRepository;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.service.storage.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.backtoyou.repository.specification.ReportSpecifications;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final CategoryRepository categoryRepository;
    private final MatchDetectionService matchDetectionService;
    private final ReportImageRepository imageRepository;
    private final ImageStorageService imageStorage;
    private final ClaimRepository claimRepository;
    private final NotificationService notificationService;
    private final ReportMapper reportMapper;

    @Transactional
    public ReportResponse create(CreateReportRequest request, User user) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        Report report = new Report();
        report.setType(request.type());
        report.setTitle(request.title().trim());
        report.setDescription(request.description().trim());
        report.setCategory(category);
        report.setCity(request.city().trim());
        report.setLocation(request.location().trim());
        report.setEventDate(request.eventDate());
        report.setStatus(ReportStatus.ACTIVE);
        report.setUser(user);

        Report saved = reportRepository.save(report);
        matchDetectionService.detectFor(saved);
        return reportMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReportResponse findById(Long id, User viewer) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id));

        if (report.getStatus() == ReportStatus.REMOVED && !canSeeRemoved(report, viewer)) {
            throw new ResourceNotFoundException("Report not found: " + id);
        }

        return reportMapper.toResponse(report);
    }

    private boolean canSeeRemoved(Report report, User viewer) {
        boolean isOwner = report.getUser().getId().equals(viewer.getId());
        boolean isStaff = viewer.getRole() == Role.MODERATOR || viewer.getRole() == Role.ADMIN;

        return isOwner || isStaff;
    }

    @Transactional(readOnly = true)
    public Page<ReportResponse> search(ReportSearchRequest filter, Pageable pageable) {
        ReportStatus status = filter.status();

        if (status == null && filter.userId() == null) {
            status = ReportStatus.ACTIVE;
        }

        if (status == ReportStatus.REMOVED) {
            throw new ForbiddenException("Removed reports are not publicly available");
        }

        Specification<Report> spec = ReportSpecifications.fromFilter(filter, status);
        return reportMapper.toPage(reportRepository.findAll(spec, pageable));
    }

    @Transactional
    public ReportResponse update(Long id, UpdateReportRequest request, User user) {
        Report report = getOwnedReport(id, user);

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        report.setTitle(request.title().trim());
        report.setDescription(request.description().trim());
        report.setCategory(category);
        report.setCity(request.city().trim());
        report.setLocation(request.location().trim());
        report.setEventDate(request.eventDate());

        Report saved = reportRepository.saveAndFlush(report);
        return reportMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id, User user) {
        Report report = getOwnedReport(id, user);

        List<String> fileNames = imageRepository.findByReportIdOrderByCreatedAtAsc(id).stream()
                .map(ReportImage::getFileName)
                .toList();

        reportRepository.delete(report);
        imageStorage.deleteAfterCommit(fileNames);
    }

    private Report getOwnedReport(Long id, User user) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id));

        if (!report.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You can only modify your own reports");
        }
        return report;
    }

    @Transactional
    public ReportResponse changeStatus(Long id, ReportStatus newStatus, User user) {
        Report report = getOwnedReport(id, user);

        if (report.getStatus() == ReportStatus.REMOVED) {
            throw new BusinessRuleException("This report has been removed by a moderator");
        }
        if (newStatus == ReportStatus.REMOVED) {
            throw new BusinessRuleException("Only moderators can remove reports");
        }
        if (report.getStatus() == newStatus) {
            return reportMapper.toResponse(report);
        }

        if (newStatus == ReportStatus.RESOLVED) {
            if (claimRepository.existsByReportIdAndStatus(id, ClaimStatus.ACCEPTED)) {
                throw new BusinessRuleException(
                        "There is an accepted claim. Complete it instead of closing the report manually");
            }

            for (Claim pending : claimRepository.findByReportIdAndStatus(id, ClaimStatus.PENDING)) {
                pending.setStatus(ClaimStatus.REJECTED);
                notificationService.notify(
                        pending.getClaimant(),
                        NotificationType.CLAIM_REJECTED,
                        "Your claim for \"" + report.getTitle() + "\" was rejected because the report was closed",
                        report.getId(),
                        pending.getId());
            }
        } else {
            if (claimRepository.existsByReportIdAndStatus(id, ClaimStatus.COMPLETED)) {
                throw new BusinessRuleException(
                        "This report was resolved through a completed claim and cannot be reopened");
            }
        }

        report.setStatus(newStatus);
        return reportMapper.toResponse(reportRepository.saveAndFlush(report));
    }
}