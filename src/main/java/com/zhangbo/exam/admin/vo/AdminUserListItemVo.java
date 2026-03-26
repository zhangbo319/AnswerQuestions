package com.zhangbo.exam.admin.vo;

import java.util.List;

public record AdminUserListItemVo(
        Long id,
        String username,
        String nickname,
        Integer status,
        Integer superAdmin,
        List<String> roleNames
) {
}
