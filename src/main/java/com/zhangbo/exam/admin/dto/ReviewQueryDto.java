package com.zhangbo.exam.admin.dto;

public record ReviewQueryDto(
        Long sessionId,
        String reviewStatus,
        String keyword,
        String entryType,
        Integer pageNo,
        Integer pageSize
) {
}
