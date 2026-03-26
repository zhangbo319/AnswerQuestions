package com.zhangbo.exam.admin.vo;

import java.util.List;

public record AdminMenuTreeVo(
        Long menuId,
        Long parentId,
        String menuName,
        String menuType,
        String routePath,
        String componentPath,
        String permKey,
        String icon,
        Integer sortNo,
        List<AdminMenuTreeVo> children
) {
}
