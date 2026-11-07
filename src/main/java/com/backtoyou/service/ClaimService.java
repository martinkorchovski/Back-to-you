package com.backtoyou.service;

import com.backtoyou.model.domain.Claim;
import com.backtoyou.model.domain.ClaimStatus;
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

        return ClaimResponse.from(claimRepository.save(claim));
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
        return ClaimResponse.from(claimRepository.saveAndFlush(claim));
    }

    @Transactional
    public ClaimResponse reject(Long claimId, User user) {
        Claim claim = getClaimForReportOwner(claimId, user);
        requireStatus(claim, ClaimStatus.PENDING);

        claim.setStatus(ClaimStatus.REJECTED);
        return ClaimResponse.from(claimRepository.saveAndFlush(claim));
    }

    @Transactional
    public ClaimResponse complete(Long claimId, User user) {
        Claim claim = getClaimForReportOwner(claimId, user);
        requireStatus(claim, ClaimStatus.ACCEPTED);

        Report report = claim.getReport();
        claim.setStatus(ClaimStatus.COMPLETED);
        report.setStatus(ReportStatus.RESOLVED);

        List<Claim> others = claimRepository.findByReportIdAndStatus(report.getId(), ClaimStatus.PENDING);
        others.forEach(other -> other.setStatus(ClaimStatus.REJECTED));

        return ClaimResponse.from(claimRepository.saveAndFlush(claim));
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