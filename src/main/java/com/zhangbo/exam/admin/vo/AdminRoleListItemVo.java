package com.zhangbo.exam.admin.vo;

public record AdminRoleListItemVo(
        Long id,
        String roleName,
        String roleKey,
        Integer status,
        long menuCount
) {
}
