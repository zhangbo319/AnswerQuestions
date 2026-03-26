package com.zhangbo.exam.admin.vo;

public record AdminMenuOptionVo(
        Long id,
        Long parentId,
        String menuName,
        String menuType
) {
}
