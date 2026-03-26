package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.OperationLogQueryDto;
import com.zhangbo.exam.admin.vo.OperationLogListItemVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.log.service.OperationLogService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/operation-log")
public class AdminOperationLogController {

    private final OperationLogService operationLogService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminOperationLogController(OperationLogService operationLogService,
                                      AdminPermissionGuard adminPermissionGuard) {
        this.operationLogService = operationLogService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<OperationLogListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                                  @RequestBody OperationLogQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "operationlog:list");
        return ApiResponse.success(operationLogService.list(queryDto));
    }
}
