package com.backtoyou.service;

import com.backtoyou.model.domain.Report;
import com.backtoyou.model.domain.ReportImage;
import com.backtoyou.model.domain.ReportStatus;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ReportImageResponse;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ReportImageRepository;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.service.storage.ImageStorageService;
import com.backtoyou.service.storage.StoredImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ReportImageService {
    private static final int MAX_IMAGES_PER_REPORT = 5;

    private final ReportRepository reportRepository;
    private final ReportImageRepository imageRepository;
    private final ImageStorageService storage;

    @Transactional
    public ReportImageResponse upload(Long reportId, MultipartFile file, User user) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));

        if (!report.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You can only add images to your own reports");
        }
        if (report.getStatus() == ReportStatus.REMOVED) {
            throw new BusinessRuleException("This report has been removed");
        }
        if (imageRepository.countByReportId(reportId) >= MAX_IMAGES_PER_REPORT) {
            throw new BusinessRuleException(
                    "A report can have at most " + MAX_IMAGES_PER_REPORT + " images");
        }

        StoredImage stored = storage.store(file);

        ReportImage image = new ReportImage();
        image.setReport(report);
        image.setFileName(stored.fileName());
        image.setContentType(stored.contentType());
        image.setSizeBytes(stored.sizeBytes());

        try {
            return ReportImageResponse.from(imageRepository.saveAndFlush(image));
        } catch (RuntimeException e) {
            storage.delete(stored.fileName());
            throw e;
        }
    }
}