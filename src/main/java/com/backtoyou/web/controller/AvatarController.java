package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.UserResponse;
import com.backtoyou.service.AvatarService;
import com.backtoyou.service.storage.ImageContent;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.time.Duration;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AvatarController {
    private final AvatarService avatarService;

    @PostMapping(value = "/users/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse upload(@RequestPart("file") MultipartFile file, @AuthenticationPrincipal User user) {
        return avatarService.upload(user, file);
    }

    @DeleteMapping("/users/me/avatar")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user) {
        avatarService.delete(user);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/avatars/{fileName}")
    public ResponseEntity<Resource> get(@PathVariable String fileName) {
        ImageContent content = avatarService.getContent(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(content.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
                .body(content.resource());
    }
}