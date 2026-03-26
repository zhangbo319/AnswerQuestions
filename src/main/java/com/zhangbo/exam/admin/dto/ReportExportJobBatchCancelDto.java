package com.zhangbo.exam.admin.dto;

import java.util.List;

public record ReportExportJobBatchCancelDto(
        List<Long> jobIds
) {
}
