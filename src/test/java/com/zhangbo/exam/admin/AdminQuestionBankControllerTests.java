package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminQuestionBankController;
import com.zhangbo.exam.admin.dto.ImportJobErrorQueryDto;
import com.zhangbo.exam.admin.dto.ImportJobQueryDto;
import com.zhangbo.exam.admin.dto.ImportJobBatchRetryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQueryDto;
import com.zhangbo.exam.admin.dto.QuestionBankQuestionSaveDto;
import com.zhangbo.exam.admin.dto.QuestionBankSaveDto;
import com.zhangbo.exam.admin.vo.QuestionBankDetailVo;
import com.zhangbo.exam.admin.vo.QuestionBankImportResultVo;
import com.zhangbo.exam.admin.vo.ImportJobErrorItemVo;
import com.zhangbo.exam.admin.vo.ImportJobErrorExportResultVo;
import com.zhangbo.exam.admin.vo.ImportJobDetailVo;
import com.zhangbo.exam.admin.vo.ImportJobListItemVo;
import com.zhangbo.exam.admin.vo.ImportJobBatchRetryResultVo;
import com.zhangbo.exam.admin.vo.QuestionBankImportTaskSubmitVo;
import com.zhangbo.exam.admin.vo.QuestionBankListItemVo;
import com.zhangbo.exam.admin.vo.QuestionBankQuestionItemVo;
import com.zhangbo.exam.admin.vo.QuestionBankQuestionOptionVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.question.service.QuestionBankService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminQuestionBankController.class)
class AdminQuestionBankControllerTests {

    private static final String AUTHORIZATION = "Bearer token-001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuestionBankService questionBankService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnQuestionBankList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:list");
        when(questionBankService.list(any(QuestionBankQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new QuestionBankListItemVo(11L, "安全题库", "exam", "manual", 1)
                ))
        );

        mockMvc.perform(post("/admin/question-bank/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new QuestionBankQueryDto("安全", "exam", 1, 20))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].bankName").value("安全题库"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:list");
    }

    @Test
    void shouldReturnQuestionBankDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:list");
        when(questionBankService.detail(eq(11L))).thenReturn(
                new QuestionBankDetailVo(
                        11L,
                        "安全题库",
                        "exam",
                        "manual",
                        1,
                        List.of(
                                new QuestionBankQuestionItemVo(
                                        101L,
                                        "single",
                                        "题目一",
                                        "A",
                                        "解析",
                                        5,
                                        1L,
                                        1,
                                        1,
                                        List.of(new QuestionBankQuestionOptionVo("A", "选项A", 1))
                                )
                        )
                )
        );

        mockMvc.perform(get("/admin/question-bank/11")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(11))
                .andExpect(jsonPath("$.data.questions[0].stem").value("题目一"))
                .andExpect(jsonPath("$.data.questions[0].options[0].optionKey").value("A"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:list");
    }

    @Test
    void shouldSaveQuestionBank() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:edit");
        when(questionBankService.save(any(QuestionBankSaveDto.class))).thenReturn(11L);

        mockMvc.perform(post("/admin/question-bank/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new QuestionBankSaveDto(null, "安全题库", "exam", "manual", 1)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(11));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:edit");
    }

    @Test
    void shouldSaveQuestionBankQuestions() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:question:save");
        when(questionBankService.saveQuestions(any(QuestionBankQuestionSaveDto.class))).thenReturn(1);

        mockMvc.perform(post("/admin/question-bank/question/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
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
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(1));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:question:save");
    }

    @Test
    void shouldImportQuestionBankQuestionsFromFile() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "questions.csv",
                "text/csv",
                """
                        questionType,stem,correctAnswer,analysis,score,categoryId,requiredFlag,sortNo,optionA,optionB
                        single,题目一,A,解析,5,1,1,1,选项A,选项B
                        """.getBytes()
        );
        when(questionBankService.importQuestionsFromFile(eq("安全题库"), eq("exam"), any()))
                .thenReturn(new QuestionBankImportResultVo(1001L, 11L, 1, 1, 0, true, List.of()));

        mockMvc.perform(multipart("/admin/question-bank/import")
                        .file(file)
                        .header("Authorization", AUTHORIZATION)
                        .param("bankName", "安全题库")
                        .param("bankType", "exam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(1001))
                .andExpect(jsonPath("$.data.bankId").value(11))
                .andExpect(jsonPath("$.data.importedCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(0))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
    }

    @Test
    void shouldReturnImportErrorsWhenQuestionBankFileInvalid() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "questions.csv",
                "text/csv",
                """
                        stem,correctAnswer
                        题目一,A
                        """.getBytes()
        );
        when(questionBankService.importQuestionsFromFile(eq("安全题库"), eq("exam"), any()))
                .thenReturn(new QuestionBankImportResultVo(
                        1002L,
                        null,
                        0,
                        1,
                        1,
                        false,
                        List.of(new QuestionBankImportResultVo.ImportErrorItem(1, "questionType", "缺少必填表头"))
                ));

        mockMvc.perform(multipart("/admin/question-bank/import")
                        .file(file)
                        .header("Authorization", AUTHORIZATION)
                        .param("bankName", "安全题库")
                        .param("bankType", "exam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(1002))
                .andExpect(jsonPath("$.data.success").value(false))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.errors[0].rowNo").value(1))
                .andExpect(jsonPath("$.data.errors[0].columnName").value("questionType"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
    }

    @Test
    void shouldReturnImportResultByJobId() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
        when(questionBankService.getImportResult(eq(1001L))).thenReturn(
                new QuestionBankImportResultVo(
                        1001L,
                        11L,
                        1,
                        1,
                        0,
                        true,
                        List.of()
                )
        );

        mockMvc.perform(get("/admin/question-bank/import-result/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(1001))
                .andExpect(jsonPath("$.data.bankId").value(11))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
    }

    @Test
    void shouldSubmitImportTaskAsync() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "questions.csv",
                "text/csv",
                """
                        questionType,stem,correctAnswer,analysis,score,categoryId,requiredFlag,sortNo,optionA,optionB
                        single,题目一,A,解析,5,1,1,1,选项A,选项B
                        """.getBytes()
        );
        when(questionBankService.submitImportTask(eq("安全题库"), eq("exam"), any()))
                .thenReturn(new QuestionBankImportTaskSubmitVo(2001L, "processing"));

        mockMvc.perform(multipart("/admin/question-bank/import-async")
                        .file(file)
                        .header("Authorization", AUTHORIZATION)
                        .param("bankName", "安全题库")
                        .param("bankType", "exam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(2001))
                .andExpect(jsonPath("$.data.jobStatus").value("processing"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
    }

    @Test
    void shouldReturnImportJobList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
        when(questionBankService.listImportJobs(any(ImportJobQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new ImportJobListItemVo(
                                1001L,
                                "questions.csv",
                                "csv",
                                "exam",
                                "finished",
                                10,
                                8,
                                2,
                                11L,
                                "安全题库",
                                1,
                                null
                        )
                ))
        );

        mockMvc.perform(post("/admin/question-bank/import-job/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ImportJobQueryDto("questions", "安全题库", "finished", "exam",
                                        LocalDateTime.of(2026, 3, 23, 0, 0),
                                        LocalDateTime.of(2026, 3, 23, 23, 59),
                                        1, 20)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].jobId").value(1001))
                .andExpect(jsonPath("$.data.records[0].bankName").value("安全题库"))
                .andExpect(jsonPath("$.data.records[0].retryCount").value(1));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
    }

    @Test
    void shouldReturnImportJobDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
        when(questionBankService.getImportJobDetail(eq(1001L))).thenReturn(
                new ImportJobDetailVo(
                        1001L,
                        "questions.csv",
                        "csv",
                        "exam",
                        "finished",
                        10,
                        8,
                        2,
                        11L,
                        "安全题库",
                        1,
                        null,
                        LocalDateTime.of(2026, 3, 23, 10, 0),
                        LocalDateTime.of(2026, 3, 23, 10, 1)
                )
        );

        mockMvc.perform(get("/admin/question-bank/import-job/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(1001))
                .andExpect(jsonPath("$.data.bankName").value("安全题库"))
                .andExpect(jsonPath("$.data.jobStatus").value("finished"))
                .andExpect(jsonPath("$.data.retryCount").value(1));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
    }

    @Test
    void shouldRetryImportJob() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
        when(questionBankService.retryImportJob(eq(1001L))).thenReturn(
                new QuestionBankImportTaskSubmitVo(2002L, "processing")
        );

        mockMvc.perform(post("/admin/question-bank/import-job/retry/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.jobId").value(2002))
                .andExpect(jsonPath("$.data.jobStatus").value("processing"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
    }

    @Test
    void shouldBatchRetryImportJobs() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
        when(questionBankService.batchRetryImportJobs(any(ImportJobBatchRetryDto.class))).thenReturn(
                new ImportJobBatchRetryResultVo(
                        2,
                        1,
                        1,
                        List.of(
                                new ImportJobBatchRetryResultVo.BatchRetryItemVo(1001L, 2003L, true, "processing", null),
                                new ImportJobBatchRetryResultVo.BatchRetryItemVo(1002L, null, false, null, "导入任务状态异常")
                        )
                )
        );

        mockMvc.perform(post("/admin/question-bank/import-job/retry/batch")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ImportJobBatchRetryDto(List.of(1001L, 1002L)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.submittedCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.items[0].sourceJobId").value(1001))
                .andExpect(jsonPath("$.data.items[0].newJobId").value(2003))
                .andExpect(jsonPath("$.data.items[1].success").value(false));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "questionbank:import");
    }

    @Test
    void shouldReturnImportJobErrorList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
        when(questionBankService.listImportJobErrors(any(ImportJobErrorQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new ImportJobErrorItemVo(2L, 1001L, 3, "score", "分值必须为正整数")
                ))
        );

        mockMvc.perform(post("/admin/question-bank/import-error/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ImportJobErrorQueryDto(1001L, 3, "score", 1, 20)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].jobId").value(1001))
                .andExpect(jsonPath("$.data.records[0].columnName").value("score"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
    }

    @Test
    void shouldReturnImportJobErrorDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
        when(questionBankService.getImportJobErrorDetail(eq(2L))).thenReturn(
                new ImportJobErrorItemVo(2L, 1001L, 3, "score", "分值必须为正整数")
        );

        mockMvc.perform(get("/admin/question-bank/import-error/2")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.jobId").value(1001))
                .andExpect(jsonPath("$.data.errorMessage").value("分值必须为正整数"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
    }

    @Test
    void shouldExportImportJobErrors() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
        when(questionBankService.exportImportJobErrors(eq(1001L))).thenReturn(
                new ImportJobErrorExportResultVo("import-errors-1001.csv", "/tmp/import-errors-1001.csv", true)
        );

        mockMvc.perform(get("/admin/question-bank/import-error/export/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.fileName").value("import-errors-1001.csv"))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "importjob:list");
    }
}
