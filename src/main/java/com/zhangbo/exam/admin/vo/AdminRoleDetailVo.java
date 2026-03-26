package com.zhangbo.exam.admin.vo;

import java.util.List;

public record AdminRoleDetailVo(
        Long id,
        String roleName,
        String roleKey,
        Integer status,
        List<Long> menuIds,
        List<AdminMenuOptionVo> menuOptions
) {
}
