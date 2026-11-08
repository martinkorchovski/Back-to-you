package com.backtoyou.service;

import com.backtoyou.model.domain.Notification;
import com.backtoyou.model.domain.NotificationType;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.NotificationResponse;
import com.backtoyou.model.dto.UnreadCountResponse;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public void notify(User recipient, NotificationType type, String message,
                       Long reportId, Long claimId) {
        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setType(type);
        notification.setMessage(message);
        notification.setReportId(reportId);
        notification.setClaimId(claimId);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> findAll(User user, boolean unreadOnly, Pageable pageable) {
        Page<Notification> page = unreadOnly ? notificationRepository.findByUserIdAndReadAtIsNull(user.getId(), pageable) : notificationRepository.findByUserId(user.getId(), pageable);

        return page.map(NotificationResponse::from);
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse countUnread(User user) {
        return new UnreadCountResponse(notificationRepository.countByUserIdAndReadAtIsNull(user.getId()));
    }

    @Transactional
    public NotificationResponse markAsRead(Long id, User user) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You can only modify your own notifications");
        }

        if (notification.getReadAt() == null) {
            notification.setReadAt(Instant.now());
        }

        return NotificationResponse.from(notification);
    }

    @Transactional
    public UnreadCountResponse markAllAsRead(User user) {
        notificationRepository.markAllAsRead(user.getId(), Instant.now());

        return new UnreadCountResponse(0);
    }
}