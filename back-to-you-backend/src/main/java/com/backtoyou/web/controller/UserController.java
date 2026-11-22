package com.backtoyou.web.controller;

import com.backtoyou.model.domain.User;
import com.backtoyou.model.dto.ChangePasswordRequest;
import com.backtoyou.model.dto.ReportResponse;
import com.backtoyou.model.dto.UpdateProfileRequest;
import com.backtoyou.model.dto.UserResponse;
import com.backtoyou.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request, @AuthenticationPrincipal User user) {
        return userService.updateProfile(user, request);
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request, @AuthenticationPrincipal User user) {
        userService.changePassword(user, request);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/reports")
    public Page<ReportResponse> myReports(@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable, @AuthenticationPrincipal User user) {
        return userService.findMyReports(user, pageable);
    }
}