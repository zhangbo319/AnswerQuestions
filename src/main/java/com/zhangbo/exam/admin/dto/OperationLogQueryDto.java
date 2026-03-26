package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record OperationLogQueryDto(
        String targetType,
        Long operatorId,
        String operationType,
        Long targetId,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
