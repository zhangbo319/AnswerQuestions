package com.zhangbo.exam.admin;

import com.zhangbo.exam.admin.controller.AdminReportController;
import com.zhangbo.exam.admin.dto.ReportQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobLogQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchCancelDto;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchRetryDto;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchCancelResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobListItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobDetailVo;
import com.zhangbo.exam.admin.vo.ReportExportJobLogItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobSubmitVo;
import com.zhangbo.exam.admin.vo.ReportExportResultVo;
import com.zhangbo.exam.admin.vo.ReportQuestionStatVo;
import com.zhangbo.exam.admin.vo.ReportSubjectiveStatVo;
import com.zhangbo.exam.admin.vo.ReportSummaryVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.report.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminReportController.class)
class AdminReportControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnReportSummary() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:refresh");
        when(reportService.summary(eq(2001L), any(ReportQueryDto.class))).thenReturn(
                new ReportSummaryVo(2001L, "企业竞赛试卷A", 120, 100, 80, 20, 98, 42, 76)
        );

        mockMvc.perform(get("/admin/report/summary/2001")
                        .header("Authorization", "Bearer token-001")
                        .param("departmentId", "od-1")
                        .param("entryType", "h5")
                        .param("startTime", "2026-03-01 00:00:00")
                        .param("endTime", "2026-03-31 23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sessionId").value(2001))
                .andExpect(jsonPath("$.data.receiverCount").value(120))
                .andExpect(jsonPath("$.data.avgScore").value(76));

        verify(reportService).summary(eq(2001L), argThat(dto ->
                "od-1".equals(dto.getDepartmentId())
                        && "h5".equals(dto.getEntryType())
                        && "2026-03-01 00:00:00".equals(dto.getStartTime())
                        && "2026-03-31 23:59:59".equals(dto.getEndTime())
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:refresh");
    }

    @Test
    void shouldReturnQuestionStats() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:refresh");
        when(reportService.questionStats(eq(2001L), any(ReportQueryDto.class))).thenReturn(new PageResponse<>(1, List.of(
                new ReportQuestionStatVo(3001L, "single", 0.8, 0.2, Map.of("A", 50, "B", 30))
        )));

        mockMvc.perform(get("/admin/report/question-stat/2001")
                        .header("Authorization", "Bearer token-001")
                        .param("departmentId", "od-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].paperQuestionId").value(3001))
                .andExpect(jsonPath("$.data.records[0].correctRate").value(0.8))
                .andExpect(jsonPath("$.data.records[0].optionDistribution.A").value(50));

        verify(reportService).questionStats(eq(2001L), argThat(dto ->
                "od-1".equals(dto.getDepartmentId())
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:refresh");
    }

    @Test
    void shouldExportReportWorkbook() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.export(eq(2001L), any(ReportQueryDto.class))).thenReturn(
                new ReportExportResultVo("报表导出-2001.xlsx", "/tmp/report-2001.xlsx", true)
        );

        mockMvc.perform(get("/admin/report/export/2001")
                        .header("Authorization", "Bearer token-001")
                        .param("departmentId", "od-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.fileName").value("报表导出-2001.xlsx"))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(reportService).export(eq(2001L), argThat(dto ->
                "od-1".equals(dto.getDepartmentId())
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldReturnSubjectiveQuestionStats() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:refresh");
        when(reportService.subjectiveQuestionStats(eq(2001L), any(ReportQueryDto.class))).thenReturn(new PageResponse<>(1, List.of(
                new ReportSubjectiveStatVo(3002L, "subjective", 2, 1, 7, 8, 6)
        )));

        mockMvc.perform(get("/admin/report/question-subjective-stat/2001")
                        .header("Authorization", "Bearer token-001")
                        .param("departmentId", "od-1")
                        .param("startTime", "2026-03-01 00:00:00")
                        .param("endTime", "2026-03-31 23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].paperQuestionId").value(3002))
                .andExpect(jsonPath("$.data.records[0].reviewedCount").value(2))
                .andExpect(jsonPath("$.data.records[0].pendingCount").value(1))
                .andExpect(jsonPath("$.data.records[0].avgScore").value(7));

        verify(reportService).subjectiveQuestionStats(eq(2001L), argThat(dto ->
                "od-1".equals(dto.getDepartmentId())
                        && "2026-03-01 00:00:00".equals(dto.getStartTime())
                        && "2026-03-31 23:59:59".equals(dto.getEndTime())
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:refresh");
    }

    @Test
    void shouldSubmitAsyncExportJob() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.submitExportJob(eq(2001L), any(ReportQueryDto.class))).thenReturn(
                new ReportExportJobSubmitVo(9001L, "processing")
        );

        mockMvc.perform(get("/admin/report/export-async/2001")
                        .header("Authorization", "Bearer token-001")
                        .param("departmentId", "od-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(9001))
                .andExpect(jsonPath("$.data.jobStatus").value("processing"));

        verify(reportService).submitExportJob(eq(2001L), argThat(dto ->
                "od-1".equals(dto.getDepartmentId())
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldReturnExportJobDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.getExportJobDetail(9001L)).thenReturn(
                new ReportExportJobDetailVo(
                        9001L,
                        2001L,
                        "report",
                        "/tmp/report-2001.xlsx",
                        "finished",
                        0L,
                        LocalDateTime.of(2026, 3, 24, 10, 0),
                        LocalDateTime.of(2026, 3, 24, 10, 1)
                )
        );

        mockMvc.perform(get("/admin/report/export-job/9001")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(9001))
                .andExpect(jsonPath("$.data.jobStatus").value("finished"))
                .andExpect(jsonPath("$.data.fileUrl").value("/tmp/report-2001.xlsx"));

        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldReturnExportJobLogs() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.listExportJobLogs(9001L)).thenReturn(List.of(
                new ReportExportJobLogItemVo(1L, 9001L, "submit", 0L, "{\"jobStatus\":\"processing\"}", LocalDateTime.of(2026, 3, 24, 10, 0)),
                new ReportExportJobLogItemVo(2L, 9001L, "cancel", 0L, "{\"jobStatus\":\"cancelled\"}", LocalDateTime.of(2026, 3, 24, 10, 1))
        ));

        mockMvc.perform(get("/admin/report/export-job/logs/9001")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].jobId").value(9001))
                .andExpect(jsonPath("$.data[0].operationType").value("submit"))
                .andExpect(jsonPath("$.data[1].operationType").value("cancel"));

        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldReturnExportJobLogList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.listExportJobLogs(any(ReportExportJobLogQueryDto.class))).thenReturn(
                new com.zhangbo.exam.common.api.PageResponse<>(1, List.of(
                        new ReportExportJobLogItemVo(1L, 9001L, "submit", 0L, "{\"jobStatus\":\"processing\"}", LocalDateTime.of(2026, 3, 24, 10, 0))
                ))
        );

        mockMvc.perform(post("/admin/report/export-job/log/list")
                        .header("Authorization", "Bearer token-001")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "jobId": 9001,
                                  "operationType": "submit",
                                  "createdAtFrom": "2026-03-24T10:00:00",
                                  "createdAtTo": "2026-03-24T10:59:59",
                                  "pageNo": 1,
                                  "pageSize": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].jobId").value(9001))
                .andExpect(jsonPath("$.data.records[0].operationType").value("submit"));

        verify(reportService).listExportJobLogs(argThat((ReportExportJobLogQueryDto dto) ->
                dto.jobId().equals(9001L)
                        && "submit".equals(dto.operationType())
                        && LocalDateTime.of(2026, 3, 24, 10, 0).equals(dto.createdAtFrom())
                        && LocalDateTime.of(2026, 3, 24, 10, 59, 59).equals(dto.createdAtTo())
                        && dto.pageNo().equals(1)
                        && dto.pageSize().equals(10)
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldReturnExportJobList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.listExportJobs(any(ReportExportJobQueryDto.class))).thenReturn(
                new com.zhangbo.exam.common.api.PageResponse<>(1, List.of(
                        new ReportExportJobListItemVo(
                                9001L,
                                2001L,
                                "report",
                                "finished",
                                "/tmp/report-2001.xlsx",
                                0L,
                                LocalDateTime.of(2026, 3, 24, 10, 0),
                                LocalDateTime.of(2026, 3, 24, 10, 1)
                        )
                ))
        );

        mockMvc.perform(post("/admin/report/export-job/list")
                        .header("Authorization", "Bearer token-001")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "sessionId": 2001,
                                  "exportType": "report",
                                  "jobStatus": "finished",
                                  "createdBy": 0,
                                  "createdAtFrom": "2026-03-24T00:00:00",
                                  "createdAtTo": "2026-03-24T23:59:59",
                                  "finishedAtFrom": "2026-03-24T10:00:00",
                                  "finishedAtTo": "2026-03-24T23:59:59",
                                  "pageNo": 1,
                                  "pageSize": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].jobId").value(9001))
                .andExpect(jsonPath("$.data.records[0].jobStatus").value("finished"))
                .andExpect(jsonPath("$.data.records[0].createdBy").value(0));

        verify(reportService).listExportJobs(argThat(dto ->
                dto.sessionId().equals(2001L)
                        && "report".equals(dto.exportType())
                        && "finished".equals(dto.jobStatus())
                        && dto.createdBy().equals(0L)
                        && LocalDateTime.of(2026, 3, 24, 0, 0).equals(dto.createdAtFrom())
                        && LocalDateTime.of(2026, 3, 24, 23, 59, 59).equals(dto.createdAtTo())
                        && LocalDateTime.of(2026, 3, 24, 10, 0).equals(dto.finishedAtFrom())
                        && LocalDateTime.of(2026, 3, 24, 23, 59, 59).equals(dto.finishedAtTo())
                        && dto.pageNo().equals(1)
                        && dto.pageSize().equals(10)
        ));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldRetryExportJob() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.retryExportJob(9001L)).thenReturn(
                new ReportExportJobSubmitVo(9002L, "processing")
        );

        mockMvc.perform(post("/admin/report/export-job/retry/9001")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(9002))
                .andExpect(jsonPath("$.data.jobStatus").value("processing"));

        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldCancelExportJob() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.cancelExportJob(9001L)).thenReturn(
                new ReportExportJobSubmitVo(9001L, "cancelled")
        );

        mockMvc.perform(post("/admin/report/export-job/cancel/9001")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(9001))
                .andExpect(jsonPath("$.data.jobStatus").value("cancelled"));

        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldBatchRetryExportJobs() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.batchRetryExportJobs(any(ReportExportJobBatchRetryDto.class))).thenReturn(
                new ReportExportJobBatchRetryResultVo(
                        2,
                        1,
                        1,
                        List.of(
                                new ReportExportJobBatchRetryResultVo.BatchRetryItemVo(9001L, 9101L, true, "processing", null),
                                new ReportExportJobBatchRetryResultVo.BatchRetryItemVo(9002L, null, false, null, "导出任务状态异常")
                        )
                )
        );

        mockMvc.perform(post("/admin/report/export-job/retry/batch")
                        .header("Authorization", "Bearer token-001")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "jobIds": [9001, 9002]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.submittedCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.items[0].newJobId").value(9101))
                .andExpect(jsonPath("$.data.items[1].errorMessage").value("导出任务状态异常"));

        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }

    @Test
    void shouldBatchCancelExportJobs() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
        when(reportService.batchCancelExportJobs(any(ReportExportJobBatchCancelDto.class))).thenReturn(
                new ReportExportJobBatchCancelResultVo(
                        2,
                        1,
                        1,
                        List.of(
                                new ReportExportJobBatchCancelResultVo.BatchCancelItemVo(9001L, true, "cancelled", null),
                                new ReportExportJobBatchCancelResultVo.BatchCancelItemVo(9002L, false, null, "导出任务状态异常")
                        )
                )
        );

        mockMvc.perform(post("/admin/report/export-job/cancel/batch")
                        .header("Authorization", "Bearer token-001")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "jobIds": [9001, 9002]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.cancelledCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.items[0].jobStatus").value("cancelled"))
                .andExpect(jsonPath("$.data.items[1].errorMessage").value("导出任务状态异常"));

        verify(adminPermissionGuard).requirePerm("Bearer token-001", "report:export");
    }
}
