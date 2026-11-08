package com.backtoyou.model.dto;

import com.backtoyou.model.domain.ClaimStatus;
import java.time.Instant;

public record ConversationResponse(
        Long claimId,
        Long reportId,
        String reportTitle,
        ClaimStatus claimStatus,
        Long otherUserId,
        String otherUserFullName,
        String lastMessage,
        Long lastMessageSenderId,
        Instant lastActivityAt,
        long unreadCount
) {
}