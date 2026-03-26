package com.zhangbo.exam.admin.dto;

public record PaperQueryDto(
        String keyword,
        String paperMode,
        String publishStatus,
        Integer pageNo,
        Integer pageSize
) {
}
