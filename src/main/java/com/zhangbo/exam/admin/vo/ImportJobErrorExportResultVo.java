package com.zhangbo.exam.admin.vo;

public record ImportJobErrorExportResultVo(
        String fileName,
        String filePath,
        Boolean success
) {
}
