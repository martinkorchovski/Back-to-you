package com.backtoyou.service;

import com.backtoyou.model.domain.Complaint;
import com.backtoyou.model.domain.ComplaintStatus;
import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ComplaintResponse;
import com.backtoyou.model.dto.CreateComplaintRequest;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ComplaintRepository;
import com.backtoyou.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final ReportRepository reportRepository;

    @Transactional
    public ComplaintResponse create(Long reportId, CreateComplaintRequest request, User reporter) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));

        if (report.getUser().getId().equals(reporter.getId())) {
            throw new ForbiddenException("You cannot file a complaint about your own report");
        }
        if (report.getStatus() == ReportStatus.REMOVED) {
            throw new BusinessRuleException("This report has already been removed");
        }
        if (complaintRepository.existsByReportIdAndReporterIdAndStatus(reportId, reporter.getId(), ComplaintStatus.OPEN)) {
            throw new BusinessRuleException("You already have an open complaint for this report");
        }

        Complaint complaint = new Complaint();
        complaint.setReport(report);
        complaint.setReporter(reporter);
        complaint.setReason(request.reason());
        complaint.setDetails(request.details() == null || request.details().isBlank() ? null : request.details().trim());
        complaint.setStatus(ComplaintStatus.OPEN);

        return ComplaintResponse.from(complaintRepository.save(complaint));
    }
}