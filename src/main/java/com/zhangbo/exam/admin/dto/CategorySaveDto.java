package com.zhangbo.exam.admin.dto;

public record CategorySaveDto(
        Long id,
        String code,
        String name,
        Integer sortNo,
        Integer status,
        String remark
) {
}
