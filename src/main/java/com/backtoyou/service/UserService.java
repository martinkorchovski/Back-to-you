package com.backtoyou.service;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ChangePasswordRequest;
import com.backtoyou.model.dto.ReportResponse;
import com.backtoyou.model.dto.UpdateProfileRequest;
import com.backtoyou.model.dto.UserResponse;
import com.backtoyou.model.exception.InvalidPasswordException;
import com.backtoyou.model.exception.ResourceNotFoundException;
import com.backtoyou.repository.ReportRepository;
import com.backtoyou.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReportMapper reportMapper;

    @Transactional
    public UserResponse updateProfile(User principal, UpdateProfileRequest request) {
        User user = loadUser(principal);
        user.setFullName(request.fullName().trim());
        user.setPhoneNumber(blankToNull(request.phoneNumber()));

        return UserResponse.from(userRepository.saveAndFlush(user));
    }

    @Transactional
    public void changePassword(User principal, ChangePasswordRequest request) {
        User user = loadUser(principal);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new InvalidPasswordException("New password must be different from the current one");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
    }

    @Transactional(readOnly = true)
    public Page<ReportResponse> findMyReports(User principal, Pageable pageable) {
        return reportMapper.toPage(reportRepository.findByUserId(principal.getId(), pageable));
    }

    private User loadUser(User principal) {
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principal.getId()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}