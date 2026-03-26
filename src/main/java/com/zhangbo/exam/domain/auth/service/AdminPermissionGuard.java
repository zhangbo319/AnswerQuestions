package com.zhangbo.exam.domain.auth.service;

import com.zhangbo.exam.admin.vo.AdminCurrentUserVo;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import org.springframework.stereotype.Component;

@Component
public class AdminPermissionGuard {

    private static final String AUTH_PREFIX = "Bearer ";
    private static final String SUPER_ADMIN_PERM = "*:*:*";

    private final AdminJwtTokenService adminJwtTokenService;
    private final AdminAuthService adminAuthService;

    public AdminPermissionGuard(AdminJwtTokenService adminJwtTokenService,
                                AdminAuthService adminAuthService) {
        this.adminJwtTokenService = adminJwtTokenService;
        this.adminAuthService = adminAuthService;
    }

    public void requirePerm(String authorization, String permKey) {
        if (authorization == null || !authorization.startsWith(AUTH_PREFIX)) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_UNAUTHORIZED);
        }
        Long userId = adminJwtTokenService.parseUserId(authorization.substring(AUTH_PREFIX.length()));
        AdminCurrentUserVo currentUser = adminAuthService.currentUser(userId);
        if (currentUser.superAdmin()) {
            return;
        }
        if (currentUser.permKeys() == null) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_UNAUTHORIZED);
        }
        boolean hasPerm = currentUser.permKeys().contains(SUPER_ADMIN_PERM)
                || currentUser.permKeys().contains(permKey);
        if (!hasPerm) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_UNAUTHORIZED);
        }
    }
}
