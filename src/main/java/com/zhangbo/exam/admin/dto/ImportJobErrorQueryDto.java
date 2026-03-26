package com.zhangbo.exam.admin.dto;

public record ImportJobErrorQueryDto(
        Long jobId,
        Integer rowNo,
        String columnName,
        Integer pageNo,
        Integer pageSize
) {
}
