package com.zhangbo.exam.domain.report.service;

import com.zhangbo.exam.admin.dto.ReportQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobLogQueryDto;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchCancelDto;
import com.zhangbo.exam.admin.dto.ReportExportJobBatchRetryDto;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobBatchCancelResultVo;
import com.zhangbo.exam.admin.vo.ReportExportJobDetailVo;
import com.zhangbo.exam.admin.vo.ReportExportJobListItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobLogItemVo;
import com.zhangbo.exam.admin.vo.ReportExportJobSubmitVo;
import com.zhangbo.exam.admin.vo.ReportQuestionStatVo;
import com.zhangbo.exam.admin.vo.ReportSubjectiveStatVo;
import com.zhangbo.exam.admin.vo.ReportSummaryVo;
import com.zhangbo.exam.admin.vo.ReportExportResultVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.answer.entity.AnswerItemEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerSheetEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobEntity;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTests {

    @Mock
    private ExamSessionMapper examSessionMapper;

    @Mock
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private AnswerSheetMapper answerSheetMapper;

    @Mock
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Mock
    private AnswerItemMapper answerItemMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ReportExportJobMapper reportExportJobMapper;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @Mock
    private Executor reportExportExecutor;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    void shouldBuildSummaryBySession() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(
                buildReceiver(1L), buildReceiver(2L), buildReceiver(3L)
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1),
                buildSheet(9002L, 60, 1),
                buildSheet(9003L, 40, 0)
        ));

        ReportSummaryVo result = reportService.summary(2001L, new ReportQueryDto());

        assertEquals(2001L, result.sessionId());
        assertEquals(3, result.receiverCount());
        assertEquals(3, result.submittedCount());
        assertEquals(2, result.passCount());
        assertEquals(1, result.failCount());
        assertEquals(80, result.highestScore());
        assertEquals(40, result.lowestScore());
        assertEquals(60, result.avgScore());
    }

    @Test
    void shouldBuildObjectiveQuestionStats() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildQuestion(3001L, "single")
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1),
                buildSheet(9002L, 60, 1)
        ));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(
                buildAnswerItem(9001L, 3001L, "[\"A\"]", 1),
                buildAnswerItem(9002L, 3001L, "[\"B\"]", 0)
        ));

        PageResponse<ReportQuestionStatVo> result = reportService.questionStats(2001L, new ReportQueryDto());

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals(3001L, result.getRecords().get(0).paperQuestionId());
        assertEquals(0.5, result.getRecords().get(0).correctRate());
        assertEquals(0.5, result.getRecords().get(0).wrongRate());
        assertEquals(1, result.getRecords().get(0).optionDistribution().get("A"));
        assertEquals(1, result.getRecords().get(0).optionDistribution().get("B"));
        assertTrue(result.getRecords().get(0).optionDistribution().size() >= 2);
    }

    @Test
    void shouldExportWorkbookToTempFile() throws Exception {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(
                buildReceiver(1L), buildReceiver(2L)
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1),
                buildSheet(9002L, 60, 1)
        ));
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildQuestion(3001L, "single")
        ));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(
                buildAnswerItem(9001L, 3001L, "[\"A\"]", 1),
                buildAnswerItem(9002L, 3001L, "[\"B\"]", 0),
                buildSubjectiveAnswerItem(9001L, 3002L, 8),
                buildSubjectiveAnswerItem(9002L, 3002L, 6)
        ));
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildQuestion(3001L, "single"),
                buildQuestion(3002L, "subjective")
        ));

        ReportExportResultVo result = reportService.export(2001L, new ReportQueryDto());

        assertEquals("报表导出-2001.xlsx", result.fileName());
        assertTrue(result.success());
        assertTrue(Files.exists(Path.of(result.filePath())));
        try (InputStream inputStream = Files.newInputStream(Path.of(result.filePath()));
             XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            assertTrue(workbook.getSheet("汇总报表") != null);
            assertTrue(workbook.getSheet("客观题统计") != null);
            assertTrue(workbook.getSheet("主观题统计") != null);
        }
        Files.deleteIfExists(Path.of(result.filePath()));
    }

    @Test
    void shouldFilterSummaryByDepartmentAndSubmitTime() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(
                buildReceiver(1L), buildReceiver(2L)
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1, 1L, LocalDateTime.of(2026, 3, 10, 10, 0)),
                buildSheet(9002L, 40, 0, 2L, LocalDateTime.of(2026, 4, 1, 10, 0))
        ));
        when(feishuUserMapper.selectBatchIds(any())).thenReturn(List.of(
                buildUser(1L, "od-1"),
                buildUser(2L, "od-2")
        ));

        ReportQueryDto queryDto = new ReportQueryDto();
        queryDto.setDepartmentId("od-1");
        queryDto.setStartTime("2026-03-01T00:00");
        queryDto.setEndTime("2026-03-31T23:59");

        ReportSummaryVo result = reportService.summary(2001L, queryDto);

        assertEquals(1, result.receiverCount());
        assertEquals(1, result.submittedCount());
        assertEquals(1, result.passCount());
        assertEquals(0, result.failCount());
        assertEquals(80, result.highestScore());
    }

    @Test
    void shouldFilterQuestionStatsByDepartmentAndSubmitTime() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildQuestion(3001L, "single")
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1, 1L, LocalDateTime.of(2026, 3, 10, 10, 0)),
                buildSheet(9002L, 60, 1, 2L, LocalDateTime.of(2026, 4, 1, 10, 0))
        ));
        when(feishuUserMapper.selectBatchIds(any())).thenReturn(List.of(
                buildUser(1L, "od-1"),
                buildUser(2L, "od-2")
        ));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(
                buildAnswerItem(9001L, 3001L, "[\"A\"]", 1),
                buildAnswerItem(9002L, 3001L, "[\"B\"]", 0)
        ));

        ReportQueryDto queryDto = new ReportQueryDto();
        queryDto.setDepartmentId("od-1");
        queryDto.setStartTime("2026-03-01T00:00");
        queryDto.setEndTime("2026-03-31T23:59");

        PageResponse<ReportQuestionStatVo> result = reportService.questionStats(2001L, queryDto);

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals(1.0, result.getRecords().get(0).correctRate());
        assertEquals(0.0, result.getRecords().get(0).wrongRate());
        assertEquals(1, result.getRecords().get(0).optionDistribution().get("A"));
    }

    @Test
    void shouldBuildSubjectiveQuestionStatsByDepartmentAndSubmitTime() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperQuestionMapper.selectList(any())).thenReturn(List.of(
                buildQuestion(3002L, "subjective")
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1, 1L, LocalDateTime.of(2026, 3, 10, 10, 0)),
                buildSheet(9002L, 60, 1, 2L, LocalDateTime.of(2026, 4, 1, 10, 0))
        ));
        when(feishuUserMapper.selectBatchIds(any())).thenReturn(List.of(
                buildUser(1L, "od-1"),
                buildUser(2L, "od-2")
        ));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(
                buildSubjectiveAnswerItem(9001L, 3002L, 8),
                buildSubjectiveAnswerItem(9001L, 3002L, 6),
                buildSubjectiveAnswerItem(9002L, 3002L, null)
        ));

        ReportQueryDto queryDto = new ReportQueryDto();
        queryDto.setDepartmentId("od-1");
        queryDto.setStartTime("2026-03-01 00:00:00");
        queryDto.setEndTime("2026-03-31 23:59:59");

        PageResponse<ReportSubjectiveStatVo> result = reportService.subjectiveQuestionStats(2001L, queryDto);

        assertEquals(1, result.getTotal());
        assertEquals(3002L, result.getRecords().get(0).paperQuestionId());
        assertEquals(2, result.getRecords().get(0).reviewedCount());
        assertEquals(0, result.getRecords().get(0).pendingCount());
        assertEquals(7, result.getRecords().get(0).avgScore());
        assertEquals(8, result.getRecords().get(0).highestScore());
        assertEquals(6, result.getRecords().get(0).lowestScore());
    }

    @Test
    void shouldFilterSummaryByEntryType() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper());
        when(examSessionReceiverMapper.selectList(any())).thenReturn(List.of(
                buildReceiver(1L), buildReceiver(2L)
        ));
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 80, 1, 1L, LocalDateTime.of(2026, 3, 10, 10, 0), "h5"),
                buildSheet(9002L, 40, 0, 2L, LocalDateTime.of(2026, 3, 10, 11, 0), "feishu")
        ));

        ReportQueryDto queryDto = new ReportQueryDto();
        queryDto.setEntryType("h5");

        ReportSummaryVo result = reportService.summary(2001L, queryDto);

        assertEquals(1, result.receiverCount());
        assertEquals(1, result.submittedCount());
        assertEquals(1, result.passCount());
        assertEquals(0, result.failCount());
        assertEquals(80, result.highestScore());
    }

    @Test
    void shouldSubmitExportJob() {
        when(examSessionMapper.selectById(2001L)).thenReturn(buildSession());
        final ReportExportJobEntity[] insertedJob = new ReportExportJobEntity[1];
        doAnswer(invocation -> {
            ReportExportJobEntity entity = invocation.getArgument(0);
            insertedJob[0] = entity;
            entity.setId(9001L);
            return 1;
        }).when(reportExportJobMapper).insert(any(ReportExportJobEntity.class));

        ReportExportJobSubmitVo result = reportService.submitExportJob(2001L, new ReportQueryDto());

        assertEquals("processing", result.jobStatus());
        assertEquals(9001L, result.jobId());
        assertNull(insertedJob[0].getCreatedBy());
    }

    @Test
    void shouldReturnExportJobDetail() {
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildReportExportJob());

        ReportExportJobDetailVo result = reportService.getExportJobDetail(9001L);

        assertEquals(9001L, result.jobId());
        assertEquals(2001L, result.sessionId());
        assertEquals("finished", result.jobStatus());
        assertEquals("/tmp/report-2001.xlsx", result.fileUrl());
        assertEquals(0L, result.createdBy());
    }

    @Test
    void shouldListExportJobLogs() {
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildReportExportJob());
        when(reportExportJobLogMapper.selectList(any())).thenReturn(List.of(
                buildReportExportJobLog(1L, 9001L, "submit", "{\"jobStatus\":\"processing\"}"),
                buildReportExportJobLog(2L, 9001L, "cancel", "{\"jobStatus\":\"cancelled\"}")
        ));

        List<ReportExportJobLogItemVo> result = reportService.listExportJobLogs(9001L);

        assertEquals(2, result.size());
        assertEquals("submit", result.get(0).operationType());
        assertEquals("cancel", result.get(1).operationType());
    }

    @Test
    void shouldListExportJobLogsWithFilters() {
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildReportExportJob());
        when(reportExportJobLogMapper.selectList(any())).thenReturn(List.of(
                buildReportExportJobLog(1L, 9001L, "submit", "{\"jobStatus\":\"processing\"}"),
                buildReportExportJobLog(2L, 9001L, "cancel", "{\"jobStatus\":\"cancelled\"}"),
                buildOldReportExportJobLog(3L, 9001L, "submit", "{\"jobStatus\":\"processing\"}")
        ));

        var result = reportService.listExportJobLogs(new ReportExportJobLogQueryDto(
                9001L,
                "submit",
                LocalDateTime.of(2026, 3, 24, 9, 59),
                LocalDateTime.of(2026, 3, 24, 10, 30),
                1,
                10
        ));

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("submit", result.getRecords().get(0).operationType());
        assertEquals(1L, result.getRecords().get(0).logId());
    }

    @Test
    void shouldListExportJobsWithMinimalFilters() {
        when(reportExportJobMapper.selectList(any())).thenReturn(List.of(
                buildReportExportJob(),
                buildProcessingReportExportJob(),
                buildOldFinishedReportExportJob()
        ));

        ReportExportJobQueryDto queryDto = new ReportExportJobQueryDto(
                2001L,
                "report",
                "finished",
                0L,
                LocalDateTime.of(2026, 3, 24, 0, 0),
                LocalDateTime.of(2026, 3, 24, 23, 59, 59),
                LocalDateTime.of(2026, 3, 24, 10, 1),
                LocalDateTime.of(2026, 3, 24, 23, 59, 59),
                1,
                10
        );
        var result = reportService.listExportJobs(queryDto);

        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        ReportExportJobListItemVo item = result.getRecords().get(0);
        assertEquals(9001L, item.jobId());
        assertEquals("finished", item.jobStatus());
        assertEquals(0L, item.createdBy());
    }

    @Test
    void shouldRetryFailedExportJob() {
        AtomicLong idGenerator = new AtomicLong(9100L);
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildFailedReportExportJob());
        final ReportExportJobEntity[] insertedJob = new ReportExportJobEntity[1];
        doAnswer(invocation -> {
            ReportExportJobEntity entity = invocation.getArgument(0);
            insertedJob[0] = entity;
            entity.setId(idGenerator.getAndIncrement());
            return 1;
        }).when(reportExportJobMapper).insert(any(ReportExportJobEntity.class));

        ReportExportJobSubmitVo result = reportService.retryExportJob(9001L);

        assertEquals(9100L, result.jobId());
        assertEquals("processing", result.jobStatus());
        assertEquals(0L, insertedJob[0].getCreatedBy());
    }

    @Test
    void shouldCancelProcessingExportJob() {
        ReportExportJobEntity entity = buildProcessingReportExportJob();
        when(reportExportJobMapper.selectById(9002L)).thenReturn(entity);

        ReportExportJobSubmitVo result = reportService.cancelExportJob(9002L);

        assertEquals(9002L, result.jobId());
        assertEquals("cancelled", result.jobStatus());
        assertEquals("cancelled", entity.getJobStatus());
    }

    @Test
    void shouldRejectRetryWhenExportJobStatusInvalid() {
        when(reportExportJobMapper.selectById(9002L)).thenReturn(buildProcessingReportExportJob());

        assertThrows(RuntimeException.class, () -> reportService.retryExportJob(9002L));
    }

    @Test
    void shouldRejectCancelWhenExportJobStatusInvalid() {
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildReportExportJob());

        assertThrows(RuntimeException.class, () -> reportService.cancelExportJob(9001L));
    }

    @Test
    void shouldBatchRetryExportJobs() {
        AtomicLong idGenerator = new AtomicLong(9200L);
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildFailedReportExportJob());
        when(reportExportJobMapper.selectById(9002L)).thenReturn(buildProcessingReportExportJob());
        doAnswer(invocation -> {
            ReportExportJobEntity entity = invocation.getArgument(0);
            entity.setId(idGenerator.getAndIncrement());
            return 1;
        }).when(reportExportJobMapper).insert(any(ReportExportJobEntity.class));

        ReportExportJobBatchRetryResultVo result = reportService.batchRetryExportJobs(new ReportExportJobBatchRetryDto(List.of(9001L, 9002L)));

        assertEquals(2, result.totalCount());
        assertEquals(1, result.submittedCount());
        assertEquals(1, result.failedCount());
        assertEquals(2, result.items().size());
        assertEquals(9200L, result.items().get(0).newJobId());
        assertTrue(result.items().get(0).success());
        assertEquals("导出任务状态异常", result.items().get(1).errorMessage());
    }

    @Test
    void shouldBatchCancelExportJobs() {
        when(reportExportJobMapper.selectById(9001L)).thenReturn(buildProcessingReportExportJob());
        when(reportExportJobMapper.selectById(9002L)).thenReturn(buildReportExportJob());

        ReportExportJobBatchCancelResultVo result = reportService.batchCancelExportJobs(
                new ReportExportJobBatchCancelDto(List.of(9001L, 9002L))
        );

        assertEquals(2, result.totalCount());
        assertEquals(1, result.cancelledCount());
        assertEquals(1, result.failedCount());
        assertEquals(2, result.items().size());
        assertTrue(result.items().get(0).success());
        assertEquals("cancelled", result.items().get(0).jobStatus());
        assertEquals("导出任务状态异常", result.items().get(1).errorMessage());
    }

    private ExamSessionEntity buildSession() {
        ExamSessionEntity entity = new ExamSessionEntity();
        entity.setId(2001L);
        entity.setPaperId(1001L);
        return entity;
    }

    private ExamPaperEntity buildPaper() {
        ExamPaperEntity entity = new ExamPaperEntity();
        entity.setId(1001L);
        entity.setPaperName("企业竞赛试卷A");
        return entity;
    }

    private ExamSessionReceiverEntity buildReceiver(Long userId) {
        ExamSessionReceiverEntity entity = new ExamSessionReceiverEntity();
        entity.setId(userId + 5000);
        entity.setSessionId(2001L);
        entity.setUserId(userId);
        return entity;
    }

    private AnswerSheetEntity buildSheet(Long id, int finalScore, int passFlag) {
        return buildSheet(id, finalScore, passFlag, 1L, LocalDateTime.of(2026, 3, 1, 10, 0));
    }

    private AnswerSheetEntity buildSheet(Long id, int finalScore, int passFlag, Long userId, LocalDateTime submitTime) {
        return buildSheet(id, finalScore, passFlag, userId, submitTime, "feishu");
    }

    private AnswerSheetEntity buildSheet(Long id, int finalScore, int passFlag, Long userId, LocalDateTime submitTime, String entryType) {
        AnswerSheetEntity entity = new AnswerSheetEntity();
        entity.setId(id);
        entity.setSessionId(2001L);
        entity.setUserId(userId);
        entity.setFinalScore(finalScore);
        entity.setPassFlag(passFlag);
        entity.setSheetStatus("finished");
        entity.setSubmitTime(submitTime);
        entity.setEntryType(entryType);
        return entity;
    }

    private FeishuUserEntity buildUser(Long id, String departmentId) {
        FeishuUserEntity entity = new FeishuUserEntity();
        entity.setId(id);
        entity.setPrimaryDepartmentId(departmentId);
        return entity;
    }

    private ExamPaperQuestionEntity buildQuestion(Long id, String questionType) {
        ExamPaperQuestionEntity entity = new ExamPaperQuestionEntity();
        entity.setId(id);
        entity.setQuestionType(questionType);
        return entity;
    }

    private AnswerItemEntity buildAnswerItem(Long sheetId, Long questionId, String userAnswer, int correctFlag) {
        AnswerItemEntity entity = new AnswerItemEntity();
        entity.setSheetId(sheetId);
        entity.setPaperQuestionId(questionId);
        entity.setUserAnswer(userAnswer);
        entity.setCorrectFlag(correctFlag);
        return entity;
    }

    private AnswerItemEntity buildSubjectiveAnswerItem(Long sheetId, Long questionId, Integer manualScore) {
        AnswerItemEntity entity = new AnswerItemEntity();
        entity.setSheetId(sheetId);
        entity.setPaperQuestionId(questionId);
        entity.setQuestionType("subjective");
        entity.setManualScore(manualScore);
        entity.setFinalScore(manualScore);
        return entity;
    }

    private ReportExportJobEntity buildReportExportJob() {
        ReportExportJobEntity entity = new ReportExportJobEntity();
        entity.setId(9001L);
        entity.setSessionId(2001L);
        entity.setExportType("report");
        entity.setFileUrl("/tmp/report-2001.xlsx");
        entity.setJobStatus("finished");
        entity.setCreatedBy(0L);
        entity.setCreatedAt(LocalDateTime.of(2026, 3, 24, 10, 0));
        entity.setFinishedAt(LocalDateTime.of(2026, 3, 24, 10, 1));
        return entity;
    }

    private ReportExportJobEntity buildProcessingReportExportJob() {
        ReportExportJobEntity entity = new ReportExportJobEntity();
        entity.setId(9002L);
        entity.setSessionId(2001L);
        entity.setExportType("report");
        entity.setFileUrl(null);
        entity.setJobStatus("processing");
        entity.setCreatedBy(0L);
        entity.setCreatedAt(LocalDateTime.of(2026, 3, 24, 10, 2));
        entity.setFinishedAt(null);
        return entity;
    }

    private ReportExportJobEntity buildFailedReportExportJob() {
        ReportExportJobEntity entity = new ReportExportJobEntity();
        entity.setId(9001L);
        entity.setSessionId(2001L);
        entity.setExportType("report");
        entity.setFileUrl(null);
        entity.setJobStatus("failed");
        entity.setFilterJson("{}");
        entity.setCreatedBy(0L);
        entity.setCreatedAt(LocalDateTime.of(2026, 3, 24, 10, 0));
        entity.setFinishedAt(LocalDateTime.of(2026, 3, 24, 10, 1));
        return entity;
    }

    private ReportExportJobEntity buildOldFinishedReportExportJob() {
        ReportExportJobEntity entity = new ReportExportJobEntity();
        entity.setId(9003L);
        entity.setSessionId(2001L);
        entity.setExportType("report");
        entity.setFileUrl("/tmp/report-old.xlsx");
        entity.setJobStatus("finished");
        entity.setCreatedBy(1L);
        entity.setCreatedAt(LocalDateTime.of(2026, 3, 23, 10, 0));
        entity.setFinishedAt(LocalDateTime.of(2026, 3, 23, 10, 1));
        return entity;
    }

    private ReportExportJobLogEntity buildReportExportJobLog(Long id, Long jobId, String operationType, String contentJson) {
        ReportExportJobLogEntity entity = new ReportExportJobLogEntity();
        entity.setId(id);
        entity.setSessionId(2001L);
        entity.setOperatorId(0L);
        entity.setOperationType(operationType);
        entity.setTargetType("report_export_job");
        entity.setTargetId(jobId);
        entity.setContentJson(contentJson);
        entity.setCreatedAt(LocalDateTime.of(2026, 3, 24, 10, 0));
        return entity;
    }

    private ReportExportJobLogEntity buildOldReportExportJobLog(Long id, Long jobId, String operationType, String contentJson) {
        ReportExportJobLogEntity entity = buildReportExportJobLog(id, jobId, operationType, contentJson);
        entity.setCreatedAt(LocalDateTime.of(2026, 3, 24, 9, 0));
        return entity;
    }
}
