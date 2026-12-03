package com.musiconline.user.controller;

import com.musiconline.auth.service.AuthService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.security.AuthUser;
import com.musiconline.user.dto.ChangePasswordRequest;
import com.musiconline.user.dto.UpdateProfileRequest;
import com.musiconline.user.dto.UserProfile;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @PutMapping("/me")
    public ApiResponse<UserProfile> updateProfile(@AuthenticationPrincipal AuthUser principal,
                                                  @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("资料已更新", authService.updateProfile(principal, request));
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> changePassword(@AuthenticationPrincipal AuthUser principal,
                                            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(principal, request);
        return ApiResponse.ok("密码已更新", null);
    }
}
