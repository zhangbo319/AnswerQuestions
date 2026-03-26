package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record OperationLogListItemVo(
        Long logId,
        Long sessionId,
        Long paperId,
        Long operatorId,
        String operatorName,
        String operationType,
        String targetType,
        Long targetId,
        String contentJson,
        LocalDateTime createdAt
) {
}
