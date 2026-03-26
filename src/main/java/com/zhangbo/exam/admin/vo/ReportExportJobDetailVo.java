package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record ReportExportJobDetailVo(
        Long jobId,
        Long sessionId,
        String exportType,
        String fileUrl,
        String jobStatus,
        Long createdBy,
        LocalDateTime createdAt,
        LocalDateTime finishedAt
) {
}
