package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record ImportJobDetailVo(
        Long jobId,
        String fileName,
        String fileType,
        String bankType,
        String jobStatus,
        Integer totalRows,
        Integer successRows,
        Integer failedRows,
        Long bankId,
        String bankName,
        Integer retryCount,
        Long retryFromJobId,
        LocalDateTime startedAt,
        LocalDateTime finishedAt
) {
}
