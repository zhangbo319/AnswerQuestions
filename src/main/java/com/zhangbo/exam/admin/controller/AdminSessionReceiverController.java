package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.SessionReceiverImportDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchQueryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardBatchRetryDto;
import com.zhangbo.exam.admin.dto.SessionSendCardDto;
import com.zhangbo.exam.admin.dto.SessionSendCardLogQueryDto;
import com.zhangbo.exam.admin.vo.SessionReceiverImportResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchSummaryVo;
import com.zhangbo.exam.admin.vo.SessionSendCardLogItemVo;
import com.zhangbo.exam.admin.vo.SessionSendCardRetryResultVo;
import com.zhangbo.exam.admin.vo.SessionSendCardResultVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.session.service.SessionReceiverService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/session")
public class AdminSessionReceiverController {

    private final SessionReceiverService sessionReceiverService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminSessionReceiverController(SessionReceiverService sessionReceiverService,
                                          AdminPermissionGuard adminPermissionGuard) {
        this.sessionReceiverService = sessionReceiverService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/receiver/import")
    public ApiResponse<SessionReceiverImportResultVo> importReceivers(@RequestHeader("Authorization") String authorization,
                                                                      @RequestBody SessionReceiverImportDto importDto) {
        adminPermissionGuard.requirePerm(authorization, "session:import");
        return ApiResponse.success(sessionReceiverService.importReceivers(importDto));
    }

    @PostMapping(value = "/receiver/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<SessionReceiverImportResultVo> importReceiversFromExcel(@RequestHeader("Authorization") String authorization,
                                                                               @RequestParam Long sessionId,
                                                                               @RequestPart("file") MultipartFile file) {
        adminPermissionGuard.requirePerm(authorization, "session:import");
        return ApiResponse.success(sessionReceiverService.importReceiversFromExcel(sessionId, file));
    }

    @PostMapping("/send-card")
    public ApiResponse<SessionSendCardResultVo> sendCard(@RequestHeader("Authorization") String authorization,
                                                         @RequestBody SessionSendCardDto sendCardDto) {
        adminPermissionGuard.requirePerm(authorization, "session:send");
        return ApiResponse.success(sessionReceiverService.sendCards(sendCardDto));
    }

    @PostMapping("/send-card/retry/{receiverId}")
    public ApiResponse<SessionSendCardRetryResultVo> retrySendCard(@RequestHeader("Authorization") String authorization,
                                                                   @PathVariable Long receiverId) {
        adminPermissionGuard.requirePerm(authorization, "session:send");
        return ApiResponse.success(sessionReceiverService.retrySendCard(receiverId));
    }

    @PostMapping("/send-card/retry/batch")
    public ApiResponse<SessionSendCardBatchRetryResultVo> batchRetrySendCard(@RequestHeader("Authorization") String authorization,
                                                                             @RequestBody SessionSendCardBatchRetryDto batchRetryDto) {
        adminPermissionGuard.requirePerm(authorization, "session:send");
        return ApiResponse.success(sessionReceiverService.batchRetrySendCards(batchRetryDto));
    }

    @GetMapping("/send-card/logs/{receiverId}")
    public ApiResponse<java.util.List<SessionSendCardLogItemVo>> sendCardLogs(@RequestHeader("Authorization") String authorization,
                                                                              @PathVariable Long receiverId) {
        adminPermissionGuard.requirePerm(authorization, "sendcard:batch:list");
        return ApiResponse.success(sessionReceiverService.listSendCardLogs(receiverId));
    }

    @GetMapping("/send-card/batch-logs/{batchNo}")
    public ApiResponse<java.util.List<SessionSendCardLogItemVo>> sendCardBatchLogs(@RequestHeader("Authorization") String authorization,
                                                                                   @PathVariable String batchNo) {
        adminPermissionGuard.requirePerm(authorization, "sendcard:batch:list");
        return ApiResponse.success(sessionReceiverService.listSendCardLogsByBatchNo(batchNo));
    }

    @PostMapping("/send-card/log/list")
    public ApiResponse<PageResponse<SessionSendCardLogItemVo>> sendCardLogList(@RequestHeader("Authorization") String authorization,
                                                                               @RequestBody SessionSendCardLogQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "sendcard:batch:list");
        return ApiResponse.success(sessionReceiverService.listSendCardLogs(queryDto));
    }

    @PostMapping("/send-card/batch-log/list")
    public ApiResponse<PageResponse<SessionSendCardLogItemVo>> sendCardBatchLogList(@RequestHeader("Authorization") String authorization,
                                                                                    @RequestBody SessionSendCardLogQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "sendcard:batch:list");
        return ApiResponse.success(sessionReceiverService.listSendCardLogsByBatch(queryDto));
    }

    @GetMapping("/send-card/batch-summary/{batchNo}")
    public ApiResponse<SessionSendCardBatchSummaryVo> sendCardBatchSummary(@RequestHeader("Authorization") String authorization,
                                                                           @PathVariable String batchNo) {
        adminPermissionGuard.requirePerm(authorization, "sendcard:batch:list");
        return ApiResponse.success(sessionReceiverService.getSendCardBatchSummary(batchNo));
    }

    @PostMapping("/send-card/batch/list")
    public ApiResponse<PageResponse<SessionSendCardBatchSummaryVo>> sendCardBatchList(@RequestHeader("Authorization") String authorization,
                                                                                      @RequestBody SessionSendCardBatchQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "sendcard:batch:list");
        return ApiResponse.success(sessionReceiverService.listSendCardBatchSummaries(queryDto));
    }
}
