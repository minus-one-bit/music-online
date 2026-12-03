package com.musiconline.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.admin.dto.AdminUserView;
import com.musiconline.common.api.PageResponse;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final AppUserMapper userMapper;

    public PageResponse<AdminUserView> list(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        LambdaQueryWrapper<AppUser> wrapper = new LambdaQueryWrapper<AppUser>()
                .and(StringUtils.hasText(keyword), w -> w
                        .like(AppUser::getUsername, keyword).or()
                        .like(AppUser::getEmail, keyword).or()
                        .like(AppUser::getDisplayName, keyword))
                .orderByDesc(AppUser::getCreatedAt);
        Page<AppUser> result = userMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
        return PageResponse.of(result.getRecords().stream().map(AdminUserView::from).toList(),
                result.getTotal(), safePage, safeSize);
    }

    @Transactional
    public AdminUserView updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BusinessException.badRequest("status 只能是 0 或 1");
        }
        AppUser user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return AdminUserView.from(user);
    }
}
