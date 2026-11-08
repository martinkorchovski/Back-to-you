package com.backtoyou.repository;

import com.backtoyou.model.domain.Message;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    @EntityGraph(attributePaths = {"sender"})
    List<Message> findByClaimIdOrderByCreatedAtAsc(Long claimId);

    @EntityGraph(attributePaths = {"sender"})
    Optional<Message> findFirstByClaimIdOrderByCreatedAtDesc(Long claimId);

    long countByClaimIdAndSenderIdNotAndReadAtIsNull(Long claimId, Long senderId);
}