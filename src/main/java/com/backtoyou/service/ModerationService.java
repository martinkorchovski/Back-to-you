package com.backtoyou.service;

import com.backtoyou.model.domain.Complaint;
import com.backtoyou.model.domain.ComplaintStatus;
import com.backtoyou.model.domain.NotificationType;
import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ComplaintResponse;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ComplaintRepository;
import com.backtoyou.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ModerationService {
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public Page<ComplaintResponse> findComplaints(ComplaintStatus status, Pageable pageable) {
        return complaintRepository.findByStatus(status, pageable).map(ComplaintResponse::from);
    }

    @Transactional
    public ComplaintResponse removeReport(Long complaintId, User moderator) {
        Complaint complaint = getOpenComplaint(complaintId);
        Report report = complaint.getReport();
        User handler = userRepository.getReferenceById(moderator.getId());
        Instant now = Instant.now();

        report.setStatus(ReportStatus.REMOVED);

        for (Complaint open : complaintRepository.findByReportIdAndStatus(report.getId(), ComplaintStatus.OPEN)) {
            open.setStatus(ComplaintStatus.RESOLVED);
            open.setHandledBy(handler);
            open.setHandledAt(now);
        }

        notificationService.notify(
                report.getUser(),
                NotificationType.REPORT_REMOVED,
                "Your report \"" + report.getTitle() + "\" was removed by a moderator",
                report.getId(),
                null);

        return ComplaintResponse.from(complaint);
    }

    @Transactional
    public ComplaintResponse dismiss(Long complaintId, User moderator) {
        Complaint complaint = getOpenComplaint(complaintId);

        complaint.setStatus(ComplaintStatus.DISMISSED);
        complaint.setHandledBy(userRepository.getReferenceById(moderator.getId()));
        complaint.setHandledAt(Instant.now());

        return ComplaintResponse.from(complaint);
    }

    private Complaint getOpenComplaint(Long complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + complaintId));

        if (complaint.getStatus() != ComplaintStatus.OPEN) {
            throw new BusinessRuleException("This complaint has already been handled");
        }

        return complaint;
    }
}