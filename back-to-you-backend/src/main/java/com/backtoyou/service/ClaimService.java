package com.backtoyou.service;

import com.backtoyou.model.domain.Claim;
import com.backtoyou.model.domain.ClaimStatus;
import com.backtoyou.model.domain.NotificationType;
import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.ReportType;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ClaimResponse;
import com.backtoyou.model.dto.CreateClaimRequest;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ClaimRepository;
import com.backtoyou.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClaimService {
    private final ClaimRepository claimRepository;
    private final ReportRepository reportRepository;
    private final NotificationService notificationService;

    @Transactional
    public ClaimResponse create(Long reportId, CreateClaimRequest request, User claimant) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));

        if (report.getUser().getId().equals(claimant.getId())) {
            throw new ForbiddenException("You cannot claim your own report");
        }
        if (report.getType() != ReportType.FOUND) {
            throw new BusinessRuleException("Claims can only be sent for FOUND reports");
        }
        if (report.getStatus() != ReportStatus.ACTIVE) {
            throw new BusinessRuleException("This report is no longer active");
        }

        boolean alreadyActive = claimRepository.existsByReportIdAndClaimantIdAndStatusIn(
                reportId, claimant.getId(), List.of(ClaimStatus.PENDING, ClaimStatus.ACCEPTED));
        if (alreadyActive) {
            throw new BusinessRuleException("You already have an active claim for this report");
        }

        Claim claim = new Claim();
        claim.setReport(report);
        claim.setClaimant(claimant);
        claim.setMessage(request.message().trim());
        claim.setPrivateProof(request.privateProof().trim());
        claim.setStatus(ClaimStatus.PENDING);

        Claim saved = claimRepository.save(claim);

        notificationService.notify(
                report.getUser(),
                NotificationType.CLAIM_RECEIVED,
                claimant.getFullName() + " sent a claim for \"" + report.getTitle() + "\"",
                report.getId(),
                saved.getId());

        return ClaimResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> findSent(User user) {
        return claimRepository.findByClaimantIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(ClaimResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> findReceived(User user) {
        return claimRepository.findByReportUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(ClaimResponse::from)
                .toList();
    }

    @Transactional
    public ClaimResponse accept(Long claimId, User user) {
        Claim claim = getClaimForReportOwner(claimId, user);
        requireStatus(claim, ClaimStatus.PENDING);

        if (claimRepository.existsByReportIdAndStatus(claim.getReport().getId(), ClaimStatus.ACCEPTED)) {
            throw new BusinessRuleException("Another claim is already accepted for this report");
        }

        claim.setStatus(ClaimStatus.ACCEPTED);
        Claim saved = claimRepository.saveAndFlush(claim);

        notifyClaimant(saved, NotificationType.CLAIM_ACCEPTED, "was accepted");
        return ClaimResponse.from(saved);
    }

    @Transactional
    public ClaimResponse reject(Long claimId, User user) {
        Claim claim = getClaimForReportOwner(claimId, user);
        requireStatus(claim, ClaimStatus.PENDING);

        claim.setStatus(ClaimStatus.REJECTED);
        Claim saved = claimRepository.saveAndFlush(claim);

        notifyClaimant(saved, NotificationType.CLAIM_REJECTED, "was rejected");
        return ClaimResponse.from(saved);
    }

    @Transactional
    public ClaimResponse complete(Long claimId, User user) {
        Claim claim = getClaimForReportOwner(claimId, user);
        requireStatus(claim, ClaimStatus.ACCEPTED);

        Report report = claim.getReport();
        claim.setStatus(ClaimStatus.COMPLETED);
        report.setStatus(ReportStatus.RESOLVED);

        List<Claim> others = claimRepository.findByReportIdAndStatus(report.getId(), ClaimStatus.PENDING);
        for (Claim other : others) {
            other.setStatus(ClaimStatus.REJECTED);
            notifyClaimant(other, NotificationType.CLAIM_REJECTED, "was rejected because the item was returned to someone else");
        }

        Claim saved = claimRepository.saveAndFlush(claim);
        notifyClaimant(saved, NotificationType.CLAIM_COMPLETED, "was marked as completed");
        return ClaimResponse.from(saved);
    }

    private void notifyClaimant(Claim claim, NotificationType type, String outcome) {
        notificationService.notify(
                claim.getClaimant(),
                type,
                "Your claim for \"" + claim.getReport().getTitle() + "\" " + outcome,
                claim.getReport().getId(),
                claim.getId());
    }

    private Claim getClaimForReportOwner(Long claimId, User user) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + claimId));

        if (!claim.getReport().getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the owner of the found report can decide on this claim");
        }
        return claim;
    }

    private void requireStatus(Claim claim, ClaimStatus expected) {
        if (claim.getStatus() != expected) {
            throw new BusinessRuleException("Claim must be " + expected + " but is " + claim.getStatus());
        }
    }
}