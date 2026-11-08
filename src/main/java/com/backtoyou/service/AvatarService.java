package com.backtoyou.service;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.UserResponse;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.UserRepository;
import com.backtoyou.service.storage.ImageContent;
import com.backtoyou.service.storage.ImageStorageService;
import com.backtoyou.service.storage.StoredImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AvatarService {
    private final UserRepository userRepository;
    private final ImageStorageService storage;

    @Transactional
    public UserResponse upload(User principal, MultipartFile file) {
        User user = loadUser(principal);
        StoredImage stored = storage.store(file);

        String oldFile = user.getProfilePictureFile();
        user.setProfilePictureFile(stored.fileName());

        try {
            userRepository.saveAndFlush(user);
        } catch (RuntimeException e) {
            storage.delete(stored.fileName());
            throw e;
        }

        if (oldFile != null) {
            storage.deleteAfterCommit(List.of(oldFile));
        }

        return UserResponse.from(user);
    }

    @Transactional
    public void delete(User principal) {
        User user = loadUser(principal);
        String oldFile = user.getProfilePictureFile();

        if (oldFile == null) {
            return;
        }

        user.setProfilePictureFile(null);
        storage.deleteAfterCommit(List.of(oldFile));
    }

    @Transactional(readOnly = true)
    public ImageContent getContent(String fileName) {
        if (!userRepository.existsByProfilePictureFile(fileName)) {
            throw new ResourceNotFoundException("Image not found");
        }

        return new ImageContent(storage.load(fileName), contentTypeFor(fileName));
    }

    private User loadUser(User principal) {
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));
    }

    private String contentTypeFor(String fileName) {
        if (fileName.endsWith(".png")) {
            return "image/png";
        }

        if (fileName.endsWith(".webp")) {
            return "image/webp";
        }

        return "image/jpeg";
    }
}