package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record SessionAccessLogListItemVo(
        Long logId,
        Long sheetId,
        Long sessionId,
        Long userId,
        String userName,
        String eventType,
        String ip,
        String deviceInfo,
        String userAgent,
        String rejectReason,
        LocalDateTime createdAt
) {
}
