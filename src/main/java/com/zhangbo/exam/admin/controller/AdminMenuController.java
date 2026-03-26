package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.AdminMenuQueryDto;
import com.zhangbo.exam.admin.dto.AdminMenuSaveDto;
import com.zhangbo.exam.admin.vo.AdminMenuDetailVo;
import com.zhangbo.exam.admin.vo.AdminMenuListItemVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.auth.service.AdminPermissionManageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/system/menu")
public class AdminMenuController {

    private final AdminPermissionManageService permissionManageService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminMenuController(AdminPermissionManageService permissionManageService,
                               AdminPermissionGuard adminPermissionGuard) {
        this.permissionManageService = permissionManageService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<List<AdminMenuListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                       @RequestBody AdminMenuQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "system:menu:list");
        return ApiResponse.success(permissionManageService.listMenus(queryDto));
    }

    @GetMapping("/{menuId}")
    public ApiResponse<AdminMenuDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                                 @PathVariable Long menuId) {
        adminPermissionGuard.requirePerm(authorization, "system:menu:list");
        return ApiResponse.success(permissionManageService.menuDetail(menuId));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody AdminMenuSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "system:menu:edit");
        return ApiResponse.success(permissionManageService.saveMenu(saveDto));
    }
}
