package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record ReportExportJobQueryDto(
        Long sessionId,
        String exportType,
        String jobStatus,
        Long createdBy,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        LocalDateTime finishedAtFrom,
        LocalDateTime finishedAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
