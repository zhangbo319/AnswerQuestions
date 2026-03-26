package com.zhangbo.exam.admin.vo;

public record AdminLoginVo(
        String accessToken,
        String tokenType,
        Long expiresIn,
        AdminCurrentUserVo userInfo
) {
}
