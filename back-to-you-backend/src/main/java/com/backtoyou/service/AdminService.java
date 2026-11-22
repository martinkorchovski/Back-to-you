package com.backtoyou.service;

import com.backtoyou.model.domain.Role;
import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.UserResponse;
import com.backtoyou.model.exception.BusinessRuleException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.UserRepository;
import com.backtoyou.repository.specification.UserSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<UserResponse> findUsers(Role role, String keyword, Pageable pageable) {
        return userRepository.findAll(UserSpecifications.fromFilter(role, keyword), pageable)
                .map(UserResponse::from);
    }

    @Transactional
    public UserResponse changeRole(Long userId, Role newRole, User admin) {
        if (admin.getId().equals(userId)) {
            throw new BusinessRuleException("You cannot change your own role");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setRole(newRole);

        return UserResponse.from(userRepository.saveAndFlush(user));
    }
}