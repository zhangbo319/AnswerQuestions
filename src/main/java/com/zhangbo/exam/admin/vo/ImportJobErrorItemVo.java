package com.zhangbo.exam.admin.vo;

public record ImportJobErrorItemVo(
        Long id,
        Long jobId,
        Integer rowNo,
        String columnName,
        String errorMessage
) {
}
