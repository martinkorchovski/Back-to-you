package com.backtoyou.service;

import com.backtoyou.model.domain.Claim;
import com.backtoyou.model.domain.Message;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ConversationResponse;
import com.backtoyou.repository.ClaimRepository;
import com.backtoyou.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final ClaimRepository claimRepository;
    private final MessageRepository messageRepository;

    @Transactional(readOnly = true)
    public List<ConversationResponse> findAll(User user) {
        return claimRepository.findAllByParticipant(user.getId()).stream()
                .map(claim -> toResponse(claim, user))
                .sorted(Comparator.comparing(ConversationResponse::lastActivityAt).reversed())
                .toList();
    }

    private ConversationResponse toResponse(Claim claim, User user) {
        boolean isClaimant = claim.getClaimant().getId().equals(user.getId());
        User other = isClaimant ? claim.getReport().getUser() : claim.getClaimant();

        Optional<Message> last = messageRepository.findFirstByClaimIdOrderByCreatedAtDesc(claim.getId());
        long unread = messageRepository.countByClaimIdAndSenderIdNotAndReadAtIsNull(claim.getId(), user.getId());

        return new ConversationResponse(
                claim.getId(),
                claim.getReport().getId(),
                claim.getReport().getTitle(),
                claim.getStatus(),
                other.getId(),
                other.getFullName(),
                last.map(Message::getContent).orElse(null),
                last.map(message -> message.getSender().getId()).orElse(null),
                last.map(Message::getCreatedAt).orElse(claim.getCreatedAt()),
                unread
        );
    }
}