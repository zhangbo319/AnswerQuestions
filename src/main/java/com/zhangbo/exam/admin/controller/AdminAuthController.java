package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.AdminLoginDto;
import com.zhangbo.exam.admin.vo.AdminCurrentUserVo;
import com.zhangbo.exam.admin.vo.AdminLoginVo;
import com.zhangbo.exam.admin.vo.AdminMenuTreeVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.domain.auth.service.AdminAuthService;
import com.zhangbo.exam.domain.auth.service.AdminJwtTokenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;
    private final AdminJwtTokenService adminJwtTokenService;

    public AdminAuthController(AdminAuthService adminAuthService, AdminJwtTokenService adminJwtTokenService) {
        this.adminAuthService = adminAuthService;
        this.adminJwtTokenService = adminJwtTokenService;
    }

    @PostMapping("/login")
    public ApiResponse<AdminLoginVo> login(@RequestBody AdminLoginDto loginDto) {
        return ApiResponse.success(adminAuthService.login(loginDto));
    }

    @GetMapping("/me")
    public ApiResponse<AdminCurrentUserVo> me(@RequestHeader("Authorization") String authorization) {
        return ApiResponse.success(adminAuthService.currentUser(parseUserId(authorization)));
    }

    @GetMapping("/menus")
    public ApiResponse<List<AdminMenuTreeVo>> menus(@RequestHeader("Authorization") String authorization) {
        return ApiResponse.success(adminAuthService.menuTree(parseUserId(authorization)));
    }

    private Long parseUserId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_UNAUTHORIZED);
        }
        return adminJwtTokenService.parseUserId(authorization.substring("Bearer ".length()));
    }
}
