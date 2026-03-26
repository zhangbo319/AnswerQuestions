package com.zhangbo.exam.admin.dto;

import java.util.List;

public record AdminRoleSaveDto(
        Long id,
        String roleName,
        String roleKey,
        Integer status,
        List<Long> menuIds
) {
}
