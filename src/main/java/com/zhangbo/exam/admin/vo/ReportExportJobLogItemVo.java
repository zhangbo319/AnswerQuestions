package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record ReportExportJobLogItemVo(
        Long logId,
        Long jobId,
        String operationType,
        Long operatorId,
        String contentJson,
        LocalDateTime createdAt
) {
}
