package com.zhangbo.exam.admin.dto;

import java.util.List;

public record AdminUserSaveDto(
        Long id,
        String username,
        String password,
        String nickname,
        Integer status,
        Integer superAdmin,
        List<Long> roleIds
) {
}
