package com.zhangbo.exam.admin.vo;

public record ImportJobListItemVo(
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
        Long retryFromJobId
) {
}
