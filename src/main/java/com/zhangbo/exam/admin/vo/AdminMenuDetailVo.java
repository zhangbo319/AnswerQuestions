package com.zhangbo.exam.admin.vo;

public record AdminMenuDetailVo(
        Long id,
        Long parentId,
        String menuName,
        String menuType,
        String routePath,
        String componentPath,
        String permKey,
        String icon,
        Integer visible,
        Integer status,
        Integer sortNo
) {
}
