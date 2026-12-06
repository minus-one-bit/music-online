package com.musiconline.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssistantRequest(
        @NotBlank(message = "请输入问题")
        @Size(max = 500, message = "问题不能超过 500 个字符")
        String message
) {
}
