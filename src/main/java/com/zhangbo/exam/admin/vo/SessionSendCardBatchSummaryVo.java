package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record SessionSendCardBatchSummaryVo(
        String batchNo,
        Long sessionId,
        Integer totalCount,
        Integer successCount,
        Integer failedCount,
        String batchStatus,
        Integer latestErrorCode,
        String latestRawErrorCode,
        String latestErrorMessage,
        LocalDateTime startedAt,
        LocalDateTime finishedAt
) {
}
