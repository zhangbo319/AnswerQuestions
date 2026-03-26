package com.zhangbo.exam.admin.dto;

public record SessionQueryDto(
        String keyword,
        String status,
        Integer pageNo,
        Integer pageSize
) {
}
