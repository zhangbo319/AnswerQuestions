package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.CategoryQueryDto;
import com.zhangbo.exam.admin.dto.CategorySaveDto;
import com.zhangbo.exam.admin.vo.CategoryListItemVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.category.service.CategoryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {

    private final CategoryService categoryService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminCategoryController(CategoryService categoryService,
                                   AdminPermissionGuard adminPermissionGuard) {
        this.categoryService = categoryService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<CategoryListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                              @RequestBody CategoryQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "category:list");
        return ApiResponse.success(categoryService.list(queryDto));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody CategorySaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "category:edit");
        return ApiResponse.success(categoryService.save(saveDto));
    }
}
