package com.zhangbo.exam.admin.dto;

public record AdminMenuSaveDto(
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
