package com.zhangbo.exam.admin.vo;

import java.util.List;

public record AdminCurrentUserVo(
        Long userId,
        String username,
        String nickname,
        boolean superAdmin,
        List<String> roleKeys,
        List<String> permKeys
) {
}
