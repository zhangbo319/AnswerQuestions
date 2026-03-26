package com.zhangbo.exam.domain.question.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.ImportJobErrorQueryDto;
import com.zhangbo.exam.admin.dto.ImportJobQueryDto;
import com.zhangbo.exam.admin.dto.ImportJobBatchRetryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQuestionSaveDto;
import com.zhangbo.exam.admin.dto.QuestionBankSaveDto;
import com.zhangbo.exam.admin.vo.ImportJobErrorItemVo;
import com.zhangbo.exam.admin.vo.ImportJobErrorExportResultVo;
import com.zhangbo.exam.admin.vo.ImportJobDetailVo;
import com.zhangbo.exam.admin.vo.ImportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.ImportJobListItemVo;
import com.zhangbo.exam.admin.vo.QuestionBankDetailVo;
import com.zhangbo.exam.admin.vo.QuestionBankImportResultVo;
import com.zhangbo.exam.admin.vo.QuestionBankImportTaskSubmitVo;
import com.zhangbo.exam.admin.vo.QuestionBankListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.category.entity.DictCategoryEntity;
import com.zhangbo.exam.domain.category.mapper.DictCategoryMapper;
import com.zhangbo.exam.domain.question.entity.QuestionBankEntity;
import com.zhangbo.exam.domain.question.entity.ImportJobEntity;
import com.zhangbo.exam.domain.question.entity.ImportJobErrorEntity;
import com.zhangbo.exam.domain.question.entity.QuestionItemEntity;
import com.zhangbo.exam.domain.question.entity.QuestionOptionEntity;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.question.mapper.ImportJobErrorMapper;
import com.zhangbo.exam.domain.question.mapper.ImportJobMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionBankMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionItemMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionOptionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionBankServiceImplTests {

    @Mock
    private QuestionBankMapper questionBankMapper;

    @Mock
    private QuestionItemMapper questionItemMapper;

    @Mock
    private QuestionOptionMapper questionOptionMapper;

    @Mock
    private DictCategoryMapper dictCategoryMapper;

    @Mock
    private ImportJobMapper importJobMapper;

    @Mock
    private ImportJobErrorMapper importJobErrorMapper;

    @Mock
    private Executor questionBankImportExecutor;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @InjectMocks
    private QuestionBankServiceImpl questionBankService;

    @Test
    void shouldReturnQuestionBankList() {
        Page<QuestionBankEntity> page = new Page<>(1, 20);
        page.setRecords(List.of(buildBank(11L, "安全题库")));
        page.setTotal(1);
        when(questionBankMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<QuestionBankListItemVo> result = questionBankService.list(new QuestionBankQueryDto("安全", "exam", 1, 20));

        assertEquals(1, result.getTotal());
        assertEquals("安全题库", result.getRecords().get(0).bankName());
    }

    @Test
    void shouldReturnQuestionBankDetailWithQuestions() {
        when(questionBankMapper.selectById(11L)).thenReturn(buildBank(11L, "安全题库"));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(buildQuestion(101L, 11L)));
        when(questionOptionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(buildOption(101L, "A", "选项A", 1)));

        QuestionBankDetailVo result = questionBankService.detail(11L);

        assertEquals(11L, result.id());
        assertEquals(1, result.questions().size());
        assertEquals("题目一", result.questions().get(0).stem());
        assertEquals(1, result.questions().get(0).options().size());
    }

    @Test
    void shouldSaveQuestionBank() {
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(11L);
            return 1;
        });

        Long result = questionBankService.save(new QuestionBankSaveDto(null, "安全题库", "exam", "manual", 1));

        assertEquals(11L, result);
        ArgumentCaptor<QuestionBankEntity> captor = ArgumentCaptor.forClass(QuestionBankEntity.class);
        verify(questionBankMapper).insert(captor.capture());
        assertEquals("安全题库", captor.getValue().getBankName());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("question_bank", logCaptor.getValue().getTargetType());
        assertEquals("save", logCaptor.getValue().getOperationType());
        assertEquals(11L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldReplaceQuestionBankQuestionsAndOptions() {
        when(questionBankMapper.selectById(11L)).thenReturn(buildBank(11L, "安全题库"));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(buildQuestion(99L, 11L)));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(101L);
            return 1;
        });

        Integer result = questionBankService.saveQuestions(
                new QuestionBankQuestionSaveDto(
                        11L,
                        List.of(
                                new QuestionBankQuestionSaveDto.QuestionItem(
                                        "single",
                                        "题目一",
                                        "A",
                                        "解析",
                                        5,
                                        1L,
                                        1,
                                        1,
                                        List.of(
                                                new QuestionBankQuestionSaveDto.OptionItem("A", "选项A", 1),
                                                new QuestionBankQuestionSaveDto.OptionItem("B", "选项B", 2)
                                        )
                                )
                        )
                )
        );

        assertEquals(1, result);
        verify(questionOptionMapper).delete(any(LambdaQueryWrapper.class));
        verify(questionItemMapper).delete(any(LambdaQueryWrapper.class));
        verify(questionItemMapper).insert(any(QuestionItemEntity.class));
        verify(questionOptionMapper, times(2)).insert(any(QuestionOptionEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("question_bank", logCaptor.getValue().getTargetType());
        assertEquals("save_questions", logCaptor.getValue().getOperationType());
        assertEquals(11L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldImportQuestionBankQuestionsFromCsvFile() {
        List<QuestionBankEntity> insertedBanks = new ArrayList<>();
        when(importJobMapper.insert(any(ImportJobEntity.class))).thenAnswer(invocation -> {
            ImportJobEntity entity = invocation.getArgument(0);
            entity.setId(1001L);
            return 1;
        });
        when(questionBankMapper.selectById(11L)).thenReturn(buildBank(11L, "安全题库"));
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(11L);
            insertedBanks.add(entity);
            return 1;
        });
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectById(1L)).thenReturn(buildCategory(1L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(101L);
            return 1;
        });

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,correctAnswer,analysis,score,categoryId,requiredFlag,sortNo,optionA,optionB
                                single,题目一,A,解析,5,1,1,1,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(11L, result.bankId());
        assertEquals(1, result.importedCount());
        assertEquals(1, result.totalCount());
        assertEquals(0, result.failedCount());
        assertEquals("csv", insertedBanks.get(0).getSourceType());
        verify(importJobMapper).insert(any(ImportJobEntity.class));
        verify(importJobMapper).updateById(argThat((ImportJobEntity entity) ->
                "finished".equals(entity.getJobStatus()) && Integer.valueOf(1).equals(entity.getSuccessRows())
        ));
        verify(questionItemMapper).insert(any(QuestionItemEntity.class));
        verify(questionOptionMapper, times(2)).insert(any(QuestionOptionEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper, atLeastOnce()).insert(logCaptor.capture());
        assertTrue(logCaptor.getAllValues().stream().anyMatch(log ->
                "question_bank".equals(log.getTargetType())
                        && "import".equals(log.getOperationType())
                        && Long.valueOf(11L).equals(log.getTargetId())
        ));
    }

    @Test
    void shouldSubmitImportTaskAsyncAndFinishImport() {
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(questionBankImportExecutor).execute(any(Runnable.class));
        when(importJobMapper.insert(any(ImportJobEntity.class))).thenAnswer(invocation -> {
            ImportJobEntity entity = invocation.getArgument(0);
            entity.setId(4001L);
            return 1;
        });
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(41L);
            return 1;
        });
        when(questionBankMapper.selectById(41L)).thenReturn(buildBank(41L, "安全题库"));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectById(1L)).thenReturn(buildCategory(1L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(501L);
            return 1;
        });

        QuestionBankImportTaskSubmitVo result = questionBankService.submitImportTask(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,correctAnswer,analysis,score,categoryId,requiredFlag,sortNo,optionA,optionB
                                single,题目一,A,解析,5,1,1,1,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(4001L, result.jobId());
        assertEquals("processing", result.jobStatus());
        verify(questionBankMapper).insert(any(QuestionBankEntity.class));
        verify(questionItemMapper).insert(any(QuestionItemEntity.class));
        verify(importJobMapper).updateById(argThat((ImportJobEntity entity) ->
                Long.valueOf(4001L).equals(entity.getId())
                        && "finished".equals(entity.getJobStatus())
                        && Integer.valueOf(1).equals(entity.getSuccessRows())
        ));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper, atLeastOnce()).insert(logCaptor.capture());
        assertTrue(logCaptor.getAllValues().stream().anyMatch(log ->
                "import_job".equals(log.getTargetType())
                        && "submit".equals(log.getOperationType())
                        && Long.valueOf(4001L).equals(log.getTargetId())
        ));
    }

    @Test
    void shouldRetryFailedImportJobAsNewAsyncTask() {
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(questionBankImportExecutor).execute(any(Runnable.class));
        when(importJobMapper.selectById(5001L)).thenReturn(buildImportJobWithSource(5001L, "questions.csv", "csv", "exam", "failed", "安全题库",
                """
                        questionType,stem,correctAnswer,analysis,score,categoryId,requiredFlag,sortNo,optionA,optionB
                        single,题目一,A,解析,5,1,1,1,选项A,选项B
                        """.getBytes(StandardCharsets.UTF_8)));
        when(importJobMapper.insert(any(ImportJobEntity.class))).thenAnswer(invocation -> {
            ImportJobEntity entity = invocation.getArgument(0);
            entity.setId(5002L);
            return 1;
        });
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(51L);
            return 1;
        });
        when(questionBankMapper.selectById(51L)).thenReturn(buildBank(51L, "安全题库"));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectById(1L)).thenReturn(buildCategory(1L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(601L);
            return 1;
        });

        QuestionBankImportTaskSubmitVo result = questionBankService.retryImportJob(5001L);

        assertEquals(5002L, result.jobId());
        assertEquals("processing", result.jobStatus());
        verify(questionBankMapper).insert(any(QuestionBankEntity.class));
        verify(questionItemMapper).insert(any(QuestionItemEntity.class));
        verify(importJobMapper).updateById(argThat((ImportJobEntity entity) ->
                Long.valueOf(5002L).equals(entity.getId())
                        && "finished".equals(entity.getJobStatus())
                        && Integer.valueOf(1).equals(entity.getSuccessRows())
        ));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper, atLeastOnce()).insert(logCaptor.capture());
        assertTrue(logCaptor.getAllValues().stream().anyMatch(log ->
                "import_job".equals(log.getTargetType())
                        && "retry".equals(log.getOperationType())
                        && Long.valueOf(5002L).equals(log.getTargetId())
        ));
    }

    @Test
    void shouldRejectRetryWhenRetryCountReachedLimit() {
        when(importJobMapper.selectById(5003L)).thenReturn(buildImportJobWithSource(
                5003L,
                "questions.csv",
                "csv",
                "exam",
                "failed",
                "安全题库",
                "questionType,stem,score\nsingle,题目一,5".getBytes(StandardCharsets.UTF_8),
                3,
                5001L
        ));

        try {
            questionBankService.retryImportJob(5003L);
        } catch (Exception exception) {
            assertEquals("导入任务已超过最大重试次数", exception.getMessage());
        }

        verify(importJobMapper, never()).insert(any(ImportJobEntity.class));
    }

    @Test
    void shouldBatchRetryImportJobsAndAggregateResult() {
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(questionBankImportExecutor).execute(any(Runnable.class));
        when(importJobMapper.selectById(6001L)).thenReturn(buildImportJobWithSource(
                6001L,
                "questions.csv",
                "csv",
                "exam",
                "failed",
                "安全题库",
                """
                        questionType,stem,correctAnswer,analysis,score,categoryId,requiredFlag,sortNo,optionA,optionB
                        single,题目一,A,解析,5,1,1,1,选项A,选项B
                        """.getBytes(StandardCharsets.UTF_8),
                1,
                null
        ));
        when(importJobMapper.selectById(6002L)).thenReturn(buildImportJobWithSource(
                6002L,
                "questions.csv",
                "csv",
                "exam",
                "finished",
                "安全题库",
                "questionType,stem,score\nsingle,题目一,5".getBytes(StandardCharsets.UTF_8),
                0,
                null
        ));
        when(importJobMapper.insert(any(ImportJobEntity.class))).thenAnswer(invocation -> {
            ImportJobEntity entity = invocation.getArgument(0);
            entity.setId(6003L);
            return 1;
        });
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(61L);
            return 1;
        });
        when(questionBankMapper.selectById(61L)).thenReturn(buildBank(61L, "安全题库"));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectById(1L)).thenReturn(buildCategory(1L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(701L);
            return 1;
        });

        ImportJobBatchRetryResultVo result = questionBankService.batchRetryImportJobs(
                new ImportJobBatchRetryDto(List.of(6001L, 6002L))
        );

        assertEquals(2, result.totalCount());
        assertEquals(1, result.submittedCount());
        assertEquals(1, result.failedCount());
        assertEquals(6001L, result.items().get(0).sourceJobId());
        assertEquals(6003L, result.items().get(0).newJobId());
        assertEquals(true, result.items().get(0).success());
        assertEquals(6002L, result.items().get(1).sourceJobId());
        assertEquals(false, result.items().get(1).success());
        assertEquals("导入任务状态异常", result.items().get(1).errorMessage());
    }

    @Test
    void shouldPersistImportErrorsWhenQuestionBankImportFails() {
        when(importJobMapper.insert(any(ImportJobEntity.class))).thenAnswer(invocation -> {
            ImportJobEntity entity = invocation.getArgument(0);
            entity.setId(2001L);
            return 1;
        });

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                stem
                                题目一
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(2, result.failedCount());
        verify(importJobMapper).insert(any(ImportJobEntity.class));
        verify(importJobErrorMapper, times(2)).insert(any(ImportJobErrorEntity.class));
        verify(importJobMapper).updateById(argThat((ImportJobEntity entity) ->
                "failed".equals(entity.getJobStatus()) && Integer.valueOf(2).equals(entity.getFailedRows())
        ));
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnImportResultByJobId() {
        when(importJobMapper.selectById(3001L)).thenReturn(buildImportJob(3001L, "finished", 2, 1, 1));
        when(importJobErrorMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildImportJobError(3001L, 2, "questionType", "必填字段不能为空")
        ));
        when(questionBankMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(buildBankWithImportJob(31L, "安全题库", 3001L));

        QuestionBankImportResultVo result = questionBankService.getImportResult(3001L);

        assertEquals(3001L, result.jobId());
        assertEquals(31L, result.bankId());
        assertEquals(2, result.totalCount());
        assertEquals(1, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals(false, result.success());
        assertEquals(1, result.errors().size());
        assertEquals("questionType", result.errors().get(0).columnName());
    }

    @Test
    void shouldReturnImportJobList() {
        Page<ImportJobEntity> page = new Page<>(1, 20);
        page.setRecords(List.of(buildImportJob(3001L, "finished", 10, 8, 2)));
        page.setTotal(1);
        when(importJobMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(questionBankMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildBankWithImportJob(31L, "安全题库", 3001L)
        ));

        PageResponse<ImportJobListItemVo> result = questionBankService.listImportJobs(
                new ImportJobQueryDto("questions", "安全题库", "finished", "exam",
                        LocalDateTime.of(2026, 3, 23, 0, 0),
                        LocalDateTime.of(2026, 3, 23, 23, 59),
                        1, 20)
        );

        assertEquals(1, result.getTotal());
        assertEquals(3001L, result.getRecords().get(0).jobId());
        assertEquals("安全题库", result.getRecords().get(0).bankName());
        assertEquals(1, result.getRecords().get(0).retryCount());
        assertNull(result.getRecords().get(0).retryFromJobId());
        verify(importJobMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        verify(questionBankMapper, times(2)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldReturnImportJobDetail() {
        when(importJobMapper.selectById(3001L)).thenReturn(buildImportJob(3001L, "finished", 10, 8, 2));
        when(questionBankMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(buildBankWithImportJob(31L, "安全题库", 3001L));

        ImportJobDetailVo result = questionBankService.getImportJobDetail(3001L);

        assertEquals(3001L, result.jobId());
        assertEquals("安全题库", result.bankName());
        assertEquals("finished", result.jobStatus());
        assertEquals(1, result.retryCount());
        assertNull(result.retryFromJobId());
    }

    @Test
    void shouldReturnImportJobErrorList() {
        Page<ImportJobErrorEntity> page = new Page<>(1, 20);
        page.setRecords(List.of(buildImportJobError(3001L, 3, "score", "分值必须为正整数")));
        page.setTotal(1);
        when(importJobErrorMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<ImportJobErrorItemVo> result = questionBankService.listImportJobErrors(
                new ImportJobErrorQueryDto(3001L, 3, "score", 1, 20)
        );

        assertEquals(1, result.getTotal());
        assertEquals(3001L, result.getRecords().get(0).jobId());
        assertEquals("score", result.getRecords().get(0).columnName());
        verify(importJobErrorMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldReturnImportJobErrorDetail() {
        when(importJobErrorMapper.selectById(2L)).thenReturn(buildImportJobErrorWithId(2L, 3001L, 3, "score", "分值必须为正整数"));

        ImportJobErrorItemVo result = questionBankService.getImportJobErrorDetail(2L);

        assertEquals(2L, result.id());
        assertEquals(3001L, result.jobId());
        assertEquals("score", result.columnName());
        assertEquals("分值必须为正整数", result.errorMessage());
    }

    @Test
    void shouldExportImportJobErrorsToCsvFile() throws Exception {
        when(importJobMapper.selectById(3001L)).thenReturn(buildImportJob(3001L, "failed", 2, 0, 2));
        when(importJobErrorMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildImportJobError(3001L, 2, "questionType", "必填字段不能为空"),
                buildImportJobError(3001L, 3, "score", "分值必须为正整数")
        ));

        ImportJobErrorExportResultVo result = questionBankService.exportImportJobErrors(3001L);

        assertEquals("import-errors-3001.csv", result.fileName());
        assertTrue(result.success());
        assertTrue(java.nio.file.Files.exists(java.nio.file.Path.of(result.filePath())));
        String content = java.nio.file.Files.readString(java.nio.file.Path.of(result.filePath()));
        assertTrue(content.contains("rowNo,columnName,errorMessage"));
        assertTrue(content.contains("2,questionType,必填字段不能为空"));
        assertTrue(content.contains("3,score,分值必须为正整数"));
    }

    @Test
    void shouldImportQuestionBankQuestionsFromXlsxFile() throws Exception {
        List<QuestionBankEntity> insertedBanks = new ArrayList<>();
        when(questionBankMapper.selectById(12L)).thenReturn(buildBank(12L, "问卷题库"));
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(12L);
            insertedBanks.add(entity);
            return 1;
        });
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectById(2L)).thenReturn(buildCategory(2L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(102L);
            return 1;
        });

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "问卷题库",
                "questionnaire",
                QuestionBankImportTestFileFactory.buildQuestionBankExcelFile(
                        "questions.xlsx",
                        new String[]{"questionType", "stem", "correctAnswer", "analysis", "score", "categoryId", "requiredFlag", "sortNo", "optionA", "optionB"},
                        new String[][]{{"multiple", "题目二", "A,B", "解析二", "10", "2", "1", "2", "选项A", "选项B"}}
                )
        );

        assertEquals(12L, result.bankId());
        assertEquals(1, result.importedCount());
        assertEquals(1, result.totalCount());
        assertEquals(0, result.failedCount());
        assertEquals("xlsx", insertedBanks.get(0).getSourceType());
        verify(questionItemMapper).insert(any(QuestionItemEntity.class));
        verify(questionOptionMapper, times(2)).insert(any(QuestionOptionEntity.class));
    }

    @Test
    void shouldImportQuestionBankQuestionsFromCsvFileByCategoryCode() {
        List<QuestionBankEntity> insertedBanks = new ArrayList<>();
        when(questionBankMapper.selectById(15L)).thenReturn(buildBank(15L, "安全题库"));
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(15L);
            insertedBanks.add(entity);
            return 1;
        });
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(buildCategory(3L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(103L);
            return 1;
        });

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,categoryCode,optionA,optionB
                                single,题目三,5,A,security,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(15L, result.bankId());
        assertEquals(1, result.importedCount());
        verify(questionItemMapper).insert(argThat((QuestionItemEntity entity) -> Long.valueOf(3L).equals(entity.getCategoryId())));
        verify(questionOptionMapper, times(2)).insert(any(QuestionOptionEntity.class));
    }

    @Test
    void shouldImportQuestionBankQuestionsFromCsvFileByCategoryName() {
        when(questionBankMapper.selectById(16L)).thenReturn(buildBank(16L, "安全题库"));
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(16L);
            return 1;
        });
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(buildCategory(4L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(104L);
            return 1;
        });

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,categoryName,optionA,optionB
                                single,题目四,5,A,安全合规,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(16L, result.bankId());
        assertEquals(1, result.importedCount());
        verify(questionItemMapper).insert(argThat((QuestionItemEntity entity) -> Long.valueOf(4L).equals(entity.getCategoryId())));
    }

    @Test
    void shouldImportDownloadedChineseTemplateCsv() {
        when(questionBankMapper.selectById(18L)).thenReturn(buildBank(18L, "模板题库"));
        when(questionBankMapper.insert(any(QuestionBankEntity.class))).thenAnswer(invocation -> {
            QuestionBankEntity entity = invocation.getArgument(0);
            entity.setId(18L);
            return 1;
        });
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dictCategoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(buildCategory(1L));
        when(questionItemMapper.insert(any(QuestionItemEntity.class))).thenAnswer(invocation -> {
            QuestionItemEntity entity = invocation.getArgument(0);
            entity.setId(180L + entity.getSortNo());
            return 1;
        });

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "模板题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "题库导入模板-示例.csv",
                        "text/csv",
                        """
                                题型,题干,正确答案,解析,分值,分类编码,是否必答,排序,选项A,选项B,选项C,选项D
                                单选,以下哪一项属于前端框架,A,Vue 3 是当前项目使用的前端框架,20,技术,1,1,Vue 3,MySQL,Redis,Nginx
                                多选,下列哪些属于常见数据库,"A,C",MySQL 和 PostgreSQL 都是数据库,30,技术,1,2,MySQL,Nginx,PostgreSQL,Vite
                                判断,JWT 常用于前后端分离认证,正确,JWT 常用于前后端分离场景的认证与鉴权,10,技术,1,3,正确,错误,,
                                填空,请填写当前系统默认管理员用户名,admin,默认管理员用户名为 admin,40,技术,1,4,,,,
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertEquals(18L, result.bankId());
        assertEquals(4, result.importedCount());
        assertEquals(4, result.totalCount());
        assertEquals(0, result.failedCount());
        verify(questionItemMapper).insert(argThat((QuestionItemEntity entity) ->
                "multiple".equals(entity.getQuestionType())
                        && "A,C".equals(entity.getCorrectAnswer())
                        && Long.valueOf(1L).equals(entity.getCategoryId())
        ));
        verify(questionOptionMapper, times(10)).insert(any(QuestionOptionEntity.class));
    }

    @Test
    void shouldReturnHeaderErrorWhenRequiredHeaderMissing() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                stem,correctAnswer
                                题目一,A
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.totalCount());
        assertEquals(2, result.failedCount());
        assertEquals("questionType", result.errors().get(0).columnName());
        assertEquals("score", result.errors().get(1).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnHeaderErrorWhenScoreHeaderMissingForExam() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem
                                single,题目一
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("score", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnMultipleHeaderErrorsWhenSeveralRequiredHeadersMissing() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                analysis
                                解析一
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(3, result.failedCount());
        assertEquals("questionType", result.errors().get(0).columnName());
        assertEquals("stem", result.errors().get(1).columnName());
        assertEquals("score", result.errors().get(2).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenRequiredValueMissing() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score
                                ,题目一,5
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.totalCount());
        assertEquals(1, result.failedCount());
        assertEquals(2, result.errors().get(0).rowNo());
        assertEquals("questionType", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenCategoryDoesNotExist() {
        when(dictCategoryMapper.selectById(999L)).thenReturn(null);

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,categoryId,optionA,optionB
                                single,题目一,5,A,999,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("categoryId", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenScoreInvalid() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,optionA,optionB
                                single,题目一,0,A,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("score", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnMultipleRowErrorsWhenOneRowHasSeveralInvalidFields() {
        when(dictCategoryMapper.selectById(999L)).thenReturn(null);

        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,categoryId
                                ,,0,999
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(4, result.failedCount());
        assertEquals(2, result.errors().get(0).rowNo());
        assertEquals("questionType", result.errors().get(0).columnName());
        assertEquals("stem", result.errors().get(1).columnName());
        assertEquals("score", result.errors().get(2).columnName());
        assertEquals("categoryId", result.errors().get(3).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenObjectiveQuestionOptionsInsufficient() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,optionA
                                single,题目一,5,A,选项A
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("optionA", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenJudgeAnswerInvalid() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer
                                judge,题目一,5,C
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("correctAnswer", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenSingleQuestionHasMultipleAnswers() throws Exception {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                QuestionBankImportTestFileFactory.buildQuestionBankExcelFile(
                        "questions.xlsx",
                        new String[]{"questionType", "stem", "score", "correctAnswer", "optionA", "optionB"},
                        new String[][]{{"single", "题目一", "5", "A,B", "选项A", "选项B"}}
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("correctAnswer", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenMultipleAnswerNotInOptions() throws Exception {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                QuestionBankImportTestFileFactory.buildQuestionBankExcelFile(
                        "questions.xlsx",
                        new String[]{"questionType", "stem", "score", "correctAnswer", "optionA", "optionB"},
                        new String[][]{{"multiple", "题目一", "5", "A,C", "选项A", "选项B"}}
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("correctAnswer", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenSubjectiveQuestionContainsObjectiveOptions() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "问卷题库",
                "questionnaire",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,optionA,optionB
                                subjective,题目一,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("optionA", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenSingleAnswerNotInOptions() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,optionA,optionB
                                single,题目一,5,C,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("correctAnswer", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenSingleAnswerMissing() {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                new MockMultipartFile(
                        "file",
                        "questions.csv",
                        "text/csv",
                        """
                                questionType,stem,score,correctAnswer,optionA,optionB
                                single,题目一,5,,选项A,选项B
                                """.getBytes(StandardCharsets.UTF_8)
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("correctAnswer", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    @Test
    void shouldReturnRowErrorWhenMultipleAnswerCountLessThanTwo() throws Exception {
        QuestionBankImportResultVo result = questionBankService.importQuestionsFromFile(
                "安全题库",
                "exam",
                QuestionBankImportTestFileFactory.buildQuestionBankExcelFile(
                        "questions.xlsx",
                        new String[]{"questionType", "stem", "score", "correctAnswer", "optionA", "optionB", "optionC"},
                        new String[][]{{"multiple", "题目一", "5", "A", "选项A", "选项B", "选项C"}}
                )
        );

        assertNull(result.bankId());
        assertEquals(0, result.importedCount());
        assertEquals(1, result.failedCount());
        assertEquals("correctAnswer", result.errors().get(0).columnName());
        verify(questionBankMapper, never()).insert(any(QuestionBankEntity.class));
    }

    private QuestionBankEntity buildBank(Long id, String bankName) {
        QuestionBankEntity entity = new QuestionBankEntity();
        entity.setId(id);
        entity.setBankName(bankName);
        entity.setBankType("exam");
        entity.setSourceType("manual");
        entity.setStatus(1);
        return entity;
    }

    private QuestionItemEntity buildQuestion(Long id, Long bankId) {
        QuestionItemEntity entity = new QuestionItemEntity();
        entity.setId(id);
        entity.setBankId(bankId);
        entity.setQuestionType("single");
        entity.setStem("题目一");
        entity.setCorrectAnswer("A");
        entity.setAnalysis("解析");
        entity.setScore(5);
        entity.setCategoryId(1L);
        entity.setRequiredFlag(1);
        entity.setSortNo(1);
        entity.setStatus(1);
        return entity;
    }

    private QuestionOptionEntity buildOption(Long questionId, String optionKey, String optionText, Integer sortNo) {
        QuestionOptionEntity entity = new QuestionOptionEntity();
        entity.setQuestionId(questionId);
        entity.setOptionKey(optionKey);
        entity.setOptionText(optionText);
        entity.setSortNo(sortNo);
        return entity;
    }

    private DictCategoryEntity buildCategory(Long id) {
        DictCategoryEntity entity = new DictCategoryEntity();
        entity.setId(id);
        entity.setCode("security");
        entity.setName("安全合规");
        entity.setStatus(1);
        return entity;
    }

    private ImportJobEntity buildImportJob(Long id, String jobStatus, int totalRows, int successRows, int failedRows) {
        ImportJobEntity entity = new ImportJobEntity();
        entity.setId(id);
        entity.setFileName("questions.csv");
        entity.setFileType("csv");
        entity.setBankName("安全题库");
        entity.setBankType("exam");
        entity.setRetryCount(1);
        entity.setJobStatus(jobStatus);
        entity.setTotalRows(totalRows);
        entity.setSuccessRows(successRows);
        entity.setFailedRows(failedRows);
        entity.setStartedAt(LocalDateTime.of(2026, 3, 23, 10, 0));
        entity.setFinishedAt(LocalDateTime.of(2026, 3, 23, 10, 1));
        return entity;
    }

    private ImportJobErrorEntity buildImportJobError(Long jobId, int rowNo, String columnName, String errorMessage) {
        ImportJobErrorEntity entity = new ImportJobErrorEntity();
        entity.setJobId(jobId);
        entity.setRowNo(rowNo);
        entity.setColumnName(columnName);
        entity.setErrorMessage(errorMessage);
        return entity;
    }

    private ImportJobErrorEntity buildImportJobErrorWithId(Long id, Long jobId, int rowNo, String columnName, String errorMessage) {
        ImportJobErrorEntity entity = buildImportJobError(jobId, rowNo, columnName, errorMessage);
        entity.setId(id);
        return entity;
    }

    private QuestionBankEntity buildBankWithImportJob(Long id, String bankName, Long importJobId) {
        QuestionBankEntity entity = buildBank(id, bankName);
        entity.setImportJobId(importJobId);
        return entity;
    }

    private ImportJobEntity buildImportJobWithSource(Long id,
                                                     String fileName,
                                                     String fileType,
                                                     String bankType,
                                                     String jobStatus,
                                                     String bankName,
                                                     byte[] fileContent) {
        return buildImportJobWithSource(id, fileName, fileType, bankType, jobStatus, bankName, fileContent, 0, null);
    }

    private ImportJobEntity buildImportJobWithSource(Long id,
                                                     String fileName,
                                                     String fileType,
                                                     String bankType,
                                                     String jobStatus,
                                                     String bankName,
                                                     byte[] fileContent,
                                                     int retryCount,
                                                     Long retryFromJobId) {
        ImportJobEntity entity = buildImportJob(id, jobStatus, 0, 0, 0);
        entity.setFileName(fileName);
        entity.setFileType(fileType);
        entity.setBankType(bankType);
        entity.setBankName(bankName);
        entity.setFileContent(fileContent);
        entity.setRetryCount(retryCount);
        entity.setRetryFromJobId(retryFromJobId);
        return entity;
    }
}
