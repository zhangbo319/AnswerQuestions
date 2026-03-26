package com.zhangbo.exam.admin.dto;

public record AdminMenuQueryDto(
        String keyword,
        Integer status,
        String menuType
) {
}
