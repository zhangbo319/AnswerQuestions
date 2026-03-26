package com.zhangbo.exam.admin.dto;

public record AdminRoleQueryDto(
        String keyword,
        Integer status,
        Integer pageNo,
        Integer pageSize
) {
}
