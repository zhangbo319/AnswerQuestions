package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record ReportExportJobListItemVo(
        Long jobId,
        Long sessionId,
        String exportType,
        String jobStatus,
        String fileUrl,
        Long createdBy,
        LocalDateTime createdAt,
        LocalDateTime finishedAt
) {
}
