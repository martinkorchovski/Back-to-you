package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.CreateMessageRequest;
import com.backtoyou.model.dto.MessageResponse;
import com.backtoyou.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims/{claimId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public ResponseEntity<MessageResponse> send(@PathVariable Long claimId, @Valid @RequestBody CreateMessageRequest request, @AuthenticationPrincipal User user) {
        MessageResponse response = messageService.send(claimId, request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<MessageResponse> conversation(@PathVariable Long claimId, @AuthenticationPrincipal User user) {
        return messageService.findConversation(claimId, user);
    }
}