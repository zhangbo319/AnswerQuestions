package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record SessionSendCardBatchQueryDto(
        Long sessionId,
        String batchNo,
        Boolean hasFailed,
        Integer errorCode,
        String rawErrorCode,
        String batchStatus,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
