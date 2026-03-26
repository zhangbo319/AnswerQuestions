package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record SessionSendCardLogItemVo(
        Long receiverId,
        String operationType,
        boolean success,
        String cardMessageId,
        String errorMessage,
        Integer errorCode,
        String rawErrorCode,
        String batchNo,
        LocalDateTime createdAt
) {
}
