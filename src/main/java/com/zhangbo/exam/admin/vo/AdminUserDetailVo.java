package com.zhangbo.exam.admin.vo;

import java.util.List;

public record AdminUserDetailVo(
        Long id,
        String username,
        String nickname,
        Integer status,
        Integer superAdmin,
        List<Long> roleIds,
        List<AdminRoleOptionVo> roleOptions
) {
}
