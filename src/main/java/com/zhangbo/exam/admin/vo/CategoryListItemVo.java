package com.zhangbo.exam.admin.vo;

public record CategoryListItemVo(
        Long id,
        String code,
        String name,
        Integer sortNo,
        Integer status,
        String remark
) {
}
