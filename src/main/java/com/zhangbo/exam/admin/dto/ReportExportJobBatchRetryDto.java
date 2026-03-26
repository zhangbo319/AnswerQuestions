package com.zhangbo.exam.admin.dto;

import java.util.List;

public record ReportExportJobBatchRetryDto(
        List<Long> jobIds
) {
}
