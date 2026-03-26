package com.zhangbo.exam.admin.vo;

public record ReportExportResultVo(
        String fileName,
        String filePath,
        boolean success
) {
}
