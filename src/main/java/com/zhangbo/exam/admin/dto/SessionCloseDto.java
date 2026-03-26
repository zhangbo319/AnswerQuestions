package com.zhangbo.exam.admin.dto;

public record SessionCloseDto(
        Long sessionId,
        String reason
) {
}
