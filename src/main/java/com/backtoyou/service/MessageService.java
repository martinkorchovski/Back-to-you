package com.backtoyou.service;

import com.backtoyou.model.domain.*;
import com.backtoyou.model.dto.CreateMessageRequest;
import com.backtoyou.model.dto.MessageResponse;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ForbiddenException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ClaimRepository;
import com.backtoyou.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;
    private final ClaimRepository claimRepository;
    private final NotificationService notificationService;

    @Transactional
    public MessageResponse send(Long claimId, CreateMessageRequest request, User sender) {
        Claim claim = getClaimForParticipant(claimId, sender);

        if (claim.getStatus() != ClaimStatus.PENDING && claim.getStatus() != ClaimStatus.ACCEPTED) {
            throw new BusinessRuleException("Messages can only be sent while the claim is PENDING or ACCEPTED");
        }

        Message message = new Message();
        message.setClaim(claim);
        message.setSender(sender);
        message.setContent(request.content().trim());

        Message saved = messageRepository.save(message);

        User recipient = claim.getClaimant().getId().equals(sender.getId())
                ? claim.getReport().getUser()
                : claim.getClaimant();

        notificationService.notify(
                recipient,
                NotificationType.NEW_MESSAGE,
                sender.getFullName() + " sent you a message about \"" + claim.getReport().getTitle() + "\"",
                claim.getReport().getId(),
                claim.getId());

        return MessageResponse.from(saved);
    }

    @Transactional
    public List<MessageResponse> findConversation(Long claimId, User user) {
        getClaimForParticipant(claimId, user);

        List<Message> messages = messageRepository.findByClaimIdOrderByCreatedAtAsc(claimId);

        Instant now = Instant.now();
        messages.stream()
                .filter(message -> !message.getSender().getId().equals(user.getId()))
                .filter(message -> message.getReadAt() == null)
                .forEach(message -> message.setReadAt(now));

        return messages.stream().map(MessageResponse::from).toList();
    }

    private Claim getClaimForParticipant(Long claimId, User user) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found: " + claimId));

        boolean isClaimant = claim.getClaimant().getId().equals(user.getId());
        boolean isReportOwner = claim.getReport().getUser().getId().equals(user.getId());

        if (!isClaimant && !isReportOwner) {
            throw new ForbiddenException("You are not a participant in this conversation");
        }
        return claim;
    }
}