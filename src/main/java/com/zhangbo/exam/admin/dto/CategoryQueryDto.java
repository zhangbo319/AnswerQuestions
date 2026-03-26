package com.zhangbo.exam.admin.dto;

public record CategoryQueryDto(
        String keyword,
        Integer status,
        Integer pageNo,
        Integer pageSize
) {
}
