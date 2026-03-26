package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record ReportExportJobLogQueryDto(
        Long jobId,
        String operationType,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
