package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.AdminUserQueryDto;
import com.zhangbo.exam.admin.dto.AdminUserSaveDto;
import com.zhangbo.exam.admin.vo.AdminUserDetailVo;
import com.zhangbo.exam.admin.vo.AdminUserListItemVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.auth.service.AdminPermissionManageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/system/user")
public class AdminUserController {

    private final AdminPermissionManageService permissionManageService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminUserController(AdminPermissionManageService permissionManageService,
                               AdminPermissionGuard adminPermissionGuard) {
        this.permissionManageService = permissionManageService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<AdminUserListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                               @RequestBody AdminUserQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "system:user:list");
        return ApiResponse.success(permissionManageService.listUsers(queryDto));
    }

    @GetMapping("/{userId}")
    public ApiResponse<AdminUserDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                                 @PathVariable Long userId) {
        adminPermissionGuard.requirePerm(authorization, "system:user:list");
        return ApiResponse.success(permissionManageService.userDetail(userId));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody AdminUserSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "system:user:edit");
        return ApiResponse.success(permissionManageService.saveUser(saveDto));
    }
}
