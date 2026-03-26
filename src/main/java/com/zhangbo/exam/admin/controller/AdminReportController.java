package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.ReportExportJobBatchRetryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchCancelDto;
import com.zhangbo.exam.admin.dto.ReportExportJobQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobLogQueryDto;
import com.zhangbo.exam.admin.dto.ReportQueryDto;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchCancelResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobDetailVo;
import com.zhangbo.exam.admin.vo.ReportExportJobListItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobLogItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobSubmitVo;
import com.zhangbo.exam.admin.vo.ReportExportResultVo;
import com.zhangbo.exam.admin.vo.ReportQuestionStatVo;
import com.zhangbo.exam.admin.vo.ReportSubjectiveStatVo;
import com.zhangbo.exam.admin.vo.ReportSummaryVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.report.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/report")
public class AdminReportController {

    private final ReportService reportService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminReportController(ReportService reportService,
                                 AdminPermissionGuard adminPermissionGuard) {
        this.reportService = reportService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @GetMapping("/summary/{sessionId}")
    public ApiResponse<ReportSummaryVo> summary(@RequestHeader("Authorization") String authorization,
                                                @PathVariable Long sessionId,
                                                ReportQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:refresh");
        return ApiResponse.success(reportService.summary(sessionId, queryDto));
    }

    @GetMapping("/question-stat/{sessionId}")
    public ApiResponse<PageResponse<ReportQuestionStatVo>> questionStats(@RequestHeader("Authorization") String authorization,
                                                                         @PathVariable Long sessionId,
                                                                         ReportQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:refresh");
        return ApiResponse.success(reportService.questionStats(sessionId, queryDto));
    }

    @GetMapping("/question-subjective-stat/{sessionId}")
    public ApiResponse<PageResponse<ReportSubjectiveStatVo>> subjectiveQuestionStats(@RequestHeader("Authorization") String authorization,
                                                                                     @PathVariable Long sessionId,
                                                                                     ReportQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:refresh");
        return ApiResponse.success(reportService.subjectiveQuestionStats(sessionId, queryDto));
    }

    @GetMapping("/export/{sessionId}")
    public ApiResponse<ReportExportResultVo> export(@RequestHeader("Authorization") String authorization,
                                                    @PathVariable Long sessionId,
                                                    ReportQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.export(sessionId, queryDto));
    }

    @GetMapping("/export-async/{sessionId}")
    public ApiResponse<ReportExportJobSubmitVo> exportAsync(@RequestHeader("Authorization") String authorization,
                                                            @PathVariable Long sessionId,
                                                            ReportQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.submitExportJob(sessionId, queryDto));
    }

    @GetMapping("/export-job/{jobId}")
    public ApiResponse<ReportExportJobDetailVo> exportJobDetail(@RequestHeader("Authorization") String authorization,
                                                                @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.getExportJobDetail(jobId));
    }

    @GetMapping("/export-job/logs/{jobId}")
    public ApiResponse<List<ReportExportJobLogItemVo>> exportJobLogs(@RequestHeader("Authorization") String authorization,
                                                                     @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.listExportJobLogs(jobId));
    }

    @PostMapping("/export-job/log/list")
    public ApiResponse<PageResponse<ReportExportJobLogItemVo>> exportJobLogList(@RequestHeader("Authorization") String authorization,
                                                                                 @RequestBody ReportExportJobLogQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.listExportJobLogs(queryDto));
    }

    @PostMapping("/export-job/list")
    public ApiResponse<PageResponse<ReportExportJobListItemVo>> exportJobList(@RequestHeader("Authorization") String authorization,
                                                                              @RequestBody ReportExportJobQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.listExportJobs(queryDto));
    }

    @PostMapping("/export-job/retry/{jobId}")
    public ApiResponse<ReportExportJobSubmitVo> retryExportJob(@RequestHeader("Authorization") String authorization,
                                                               @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.retryExportJob(jobId));
    }

    @PostMapping("/export-job/cancel/{jobId}")
    public ApiResponse<ReportExportJobSubmitVo> cancelExportJob(@RequestHeader("Authorization") String authorization,
                                                                @PathVariable Long jobId) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.cancelExportJob(jobId));
    }

    @PostMapping("/export-job/cancel/batch")
    public ApiResponse<ReportExportJobBatchCancelResultVo> batchCancelExportJobs(@RequestHeader("Authorization") String authorization,
                                                                                 @RequestBody ReportExportJobBatchCancelDto cancelDto) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.batchCancelExportJobs(cancelDto));
    }

    @PostMapping("/export-job/retry/batch")
    public ApiResponse<ReportExportJobBatchRetryResultVo> batchRetryExportJobs(@RequestHeader("Authorization") String authorization,
                                                                               @RequestBody ReportExportJobBatchRetryDto retryDto) {
        adminPermissionGuard.requirePerm(authorization, "report:export");
        return ApiResponse.success(reportService.batchRetryExportJobs(retryDto));
    }
}
