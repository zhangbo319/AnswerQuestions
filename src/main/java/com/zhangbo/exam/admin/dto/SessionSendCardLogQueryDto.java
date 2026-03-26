package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record SessionSendCardLogQueryDto(
        Long receiverId,
        String operationType,
        Boolean success,
        Integer errorCode,
        String rawErrorCode,
        String batchNo,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
