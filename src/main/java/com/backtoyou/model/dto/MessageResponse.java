package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Message;

import java.time.Instant;

public record MessageResponse(
        Long id,
        Long claimId,
        Long senderId,
        String senderFullName,
        String content,
        Instant readAt,
        Instant createdAt
) {
    public static MessageResponse from(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getClaim().getId(),
                message.getSender().getId(),
                message.getSender().getFullName(),
                message.getContent(),
                message.getReadAt(),
                message.getCreatedAt()
        );
    }
}