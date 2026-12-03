package com.musiconline.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Pattern(regexp = "^[a-zA-Z0-9_]{3,24}$", message = "用户名只能包含字母、数字、下划线，长度 3-24")
        String username,

        @NotBlank
        @Email(message = "邮箱格式不正确")
        @Size(max = 128)
        String email,

        @NotBlank
        @Size(min = 8, max = 64, message = "密码长度需为 8-64 位")
        String password,

        @Size(max = 50)
        String displayName
) {
}
