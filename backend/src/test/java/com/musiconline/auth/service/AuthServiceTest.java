package com.musiconline.auth.service;

import com.musiconline.auth.dto.AuthResponse;
import com.musiconline.auth.dto.LoginRequest;
import com.musiconline.auth.dto.RegisterRequest;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.security.AuthUser;
import com.musiconline.security.JwtService;
import com.musiconline.security.TokenBlacklistService;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private TokenBlacklistService blacklistService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("注册时写入 BCrypt 哈希与 USER 角色")
    void registerHashesPassword() {
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$hash");
        when(userMapper.insert(any(AppUser.class))).thenReturn(1);
        when(jwtService.generate(any())).thenReturn("token");
        when(jwtService.accessTokenTtlSeconds()).thenReturn(7200L);

        AuthResponse response = authService.register(
                new RegisterRequest("demo", "demo@music.local", "Password123", "Demo"));

        assertThat(response.accessToken()).isEqualTo("token");
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        org.mockito.Mockito.verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("$2a$hash");
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
        assertThat(captor.getValue().getEmail()).isEqualTo("demo@music.local");
    }

    @Test
    @DisplayName("用户名重复时注册失败")
    void registerRejectsDuplicateUsername() {
        when(userMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("demo", "demo@music.local", "Password123", null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名");
    }

    @Test
    @DisplayName("登录成功后签发 token")
    void loginIssuesToken() {
        AuthUser principal = new AuthUser(7L, "demo@music.local", "demo", "hash", "USER", true);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(authentication);

        AppUser user = new AppUser();
        user.setId(7L);
        user.setUsername("demo");
        user.setEmail("demo@music.local");
        user.setRole("USER");
        when(userMapper.selectById(7L)).thenReturn(user);
        when(jwtService.generate(user)).thenReturn("token");
        when(jwtService.accessTokenTtlSeconds()).thenReturn(7200L);

        AuthResponse response = authService.login(new LoginRequest("demo@music.local", "Password123"));

        assertThat(response.accessToken()).isEqualTo("token");
        assertThat(response.user().username()).isEqualTo("demo");
    }
}
