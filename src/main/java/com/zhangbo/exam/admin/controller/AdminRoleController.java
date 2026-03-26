package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.AdminRoleQueryDto;
import com.zhangbo.exam.admin.dto.AdminRoleSaveDto;
import com.zhangbo.exam.admin.vo.AdminRoleDetailVo;
import com.zhangbo.exam.admin.vo.AdminRoleListItemVo;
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
@RequestMapping("/admin/system/role")
public class AdminRoleController {

    private final AdminPermissionManageService permissionManageService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminRoleController(AdminPermissionManageService permissionManageService,
                               AdminPermissionGuard adminPermissionGuard) {
        this.permissionManageService = permissionManageService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<AdminRoleListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                               @RequestBody AdminRoleQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "system:role:list");
        return ApiResponse.success(permissionManageService.listRoles(queryDto));
    }

    @GetMapping("/{roleId}")
    public ApiResponse<AdminRoleDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                                 @PathVariable Long roleId) {
        adminPermissionGuard.requirePerm(authorization, "system:role:list");
        return ApiResponse.success(permissionManageService.roleDetail(roleId));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody AdminRoleSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "system:role:edit");
        return ApiResponse.success(permissionManageService.saveRole(saveDto));
    }
}
