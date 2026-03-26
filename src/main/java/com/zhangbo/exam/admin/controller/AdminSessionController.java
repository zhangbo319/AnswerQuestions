package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.SessionCloseDto;
import com.zhangbo.exam.admin.dto.SessionAccessLogQueryDto;
import com.zhangbo.exam.admin.dto.SessionPublishCheckDto;
import com.zhangbo.exam.admin.dto.SessionPublishDto;
import com.zhangbo.exam.admin.dto.SessionQueryDto;
import com.zhangbo.exam.admin.dto.SessionReceiverQueryDto;
import com.zhangbo.exam.admin.dto.SessionSaveDto;
import com.zhangbo.exam.admin.vo.SessionActionResultVo;
import com.zhangbo.exam.admin.vo.SessionAccessLogListItemVo;
import com.zhangbo.exam.admin.vo.SessionDetailVo;
import com.zhangbo.exam.admin.vo.SessionListItemVo;
import com.zhangbo.exam.admin.vo.SessionPublishCheckVo;
import com.zhangbo.exam.admin.vo.SessionReceiverListItemVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.session.service.SessionReceiverService;
import com.zhangbo.exam.domain.session.service.SessionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/session")
public class AdminSessionController {

    private final SessionService sessionService;
    private final SessionReceiverService sessionReceiverService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminSessionController(SessionService sessionService,
                                  SessionReceiverService sessionReceiverService,
                                  AdminPermissionGuard adminPermissionGuard) {
        this.sessionService = sessionService;
        this.sessionReceiverService = sessionReceiverService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<SessionListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                             @RequestBody SessionQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "session:list");
        return ApiResponse.success(sessionService.list(queryDto));
    }

    @GetMapping("/{sessionId}")
    public ApiResponse<SessionDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                               @PathVariable Long sessionId) {
        adminPermissionGuard.requirePerm(authorization, "session:list");
        return ApiResponse.success(sessionService.detail(sessionId));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody SessionSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "session:edit");
        return ApiResponse.success(sessionService.save(saveDto));
    }

    @PostMapping("/publish-check")
    public ApiResponse<SessionPublishCheckVo> publishCheck(@RequestHeader("Authorization") String authorization,
                                                           @RequestBody SessionPublishCheckDto publishCheckDto) {
        adminPermissionGuard.requirePerm(authorization, "session:publish");
        return ApiResponse.success(sessionService.publishCheck(publishCheckDto));
    }

    @PostMapping("/publish")
    public ApiResponse<SessionActionResultVo> publish(@RequestHeader("Authorization") String authorization,
                                                      @RequestBody SessionPublishDto publishDto) {
        adminPermissionGuard.requirePerm(authorization, "session:publish");
        return ApiResponse.success(sessionService.publish(publishDto));
    }

    @PostMapping("/close")
    public ApiResponse<SessionActionResultVo> close(@RequestHeader("Authorization") String authorization,
                                                    @RequestBody SessionCloseDto closeDto) {
        adminPermissionGuard.requirePerm(authorization, "session:close");
        return ApiResponse.success(sessionService.close(closeDto));
    }

    @PostMapping("/receiver/list")
    public ApiResponse<PageResponse<SessionReceiverListItemVo>> receiverList(@RequestHeader("Authorization") String authorization,
                                                                             @RequestBody SessionReceiverQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "session:list");
        return ApiResponse.success(sessionReceiverService.list(queryDto));
    }

    @PostMapping("/access-log/list")
    public ApiResponse<PageResponse<SessionAccessLogListItemVo>> accessLogList(@RequestHeader("Authorization") String authorization,
                                                                               @RequestBody SessionAccessLogQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "session:list");
        return ApiResponse.success(sessionService.listAccessLogs(queryDto));
    }
}
