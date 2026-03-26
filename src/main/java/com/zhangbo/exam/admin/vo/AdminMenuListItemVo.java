package com.zhangbo.exam.admin.vo;

import java.util.List;

public record AdminMenuListItemVo(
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
        Integer sortNo,
        List<AdminMenuListItemVo> children
) {
}
