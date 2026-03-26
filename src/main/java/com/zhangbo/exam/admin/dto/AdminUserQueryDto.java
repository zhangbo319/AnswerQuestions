package com.zhangbo.exam.admin.dto;

public record AdminUserQueryDto(
        String keyword,
        Integer status,
        Integer pageNo,
        Integer pageSize
) {
}
