package com.musiconline.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musiconline.auth.dto.AuthResponse;
import com.musiconline.auth.dto.LoginRequest;
import com.musiconline.auth.dto.RegisterRequest;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.security.AuthUser;
import com.musiconline.security.JwtService;
import com.musiconline.security.TokenBlacklistService;
import com.musiconline.user.Roles;
import com.musiconline.user.dto.ChangePasswordRequest;
import com.musiconline.user.dto.UpdateProfileRequest;
import com.musiconline.user.dto.UserProfile;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (countByUsername(request.username()) > 0) {
            throw BusinessException.conflict("用户名已被占用");
        }
        if (countByEmail(request.email()) > 0) {
            throw BusinessException.conflict("邮箱已被注册");
        }

        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(displayName(request.displayName(), request.username()));
        user.setRole(Roles.USER);
        user.setStatus(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw BusinessException.conflict("用户名或邮箱已被占用");
        }
        return issue(user);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        AuthUser principal = (AuthUser) authentication.getPrincipal();
        AppUser user = userMapper.selectById(principal.getId());
        if (user == null) {
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }
        return issue(user);
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return;
        }
        try {
            JwtService.JwtClaims claims = jwtService.parse(authorizationHeader.substring(7).trim());
            blacklistService.blacklist(claims.jti(), jwtService.remainingTtl(claims));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }

    public UserProfile me(AuthUser principal) {
        return UserProfile.from(requireUser(principal.getId()));
    }

    @Transactional
    public UserProfile updateProfile(AuthUser principal, UpdateProfileRequest request) {
        AppUser user = requireUser(principal.getId());
        if (request.displayName() != null) {
            user.setDisplayName(request.displayName().trim());
        }
        if (request.avatarUrl() != null) {
            user.setAvatarPath(request.avatarUrl());
        }
        if (request.bio() != null) {
            user.setBio(request.bio());
        }
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return UserProfile.from(user);
    }

    @Transactional
    public void changePassword(AuthUser principal, ChangePasswordRequest request) {
        AppUser user = requireUser(principal.getId());
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw BusinessException.badRequest("原密码不正确");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw BusinessException.badRequest("新密码不能与原密码相同");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private AuthResponse issue(AppUser user) {
        String token = jwtService.generate(user);
        return AuthResponse.bearer(token, jwtService.accessTokenTtlSeconds(), UserProfile.from(user));
    }

    private AppUser requireUser(Long id) {
        AppUser user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return user;
    }

    private long countByUsername(String username) {
        return userMapper.selectCount(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getUsername, username.trim()));
    }

    private long countByEmail(String email) {
        return userMapper.selectCount(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getEmail, email.trim().toLowerCase()));
    }

    private String displayName(String requested, String username) {
        return requested == null || requested.isBlank() ? username : requested.trim();
    }
}
