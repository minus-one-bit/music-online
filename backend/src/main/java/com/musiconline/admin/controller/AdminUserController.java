package com.musiconline.admin.controller;

import com.musiconline.admin.dto.AdminUserView;
import com.musiconline.admin.dto.UpdateUserStatusRequest;
import com.musiconline.admin.service.AdminUserService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public ApiResponse<PageResponse<AdminUserView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminUserService.list(keyword, page, size));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<AdminUserView> updateStatus(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateUserStatusRequest request) {
        return ApiResponse.ok("用户状态已更新", adminUserService.updateStatus(id, request.status()));
    }
}
