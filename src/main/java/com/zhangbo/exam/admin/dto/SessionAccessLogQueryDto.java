package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record SessionAccessLogQueryDto(
        Long sessionId,
        Long userId,
        String eventType,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
