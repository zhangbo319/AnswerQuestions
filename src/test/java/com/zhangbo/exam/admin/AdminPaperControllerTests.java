package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminPaperController;
import com.zhangbo.exam.admin.dto.PaperPublishCheckDto;
import com.zhangbo.exam.admin.dto.PaperCopyVersionDto;
import com.zhangbo.exam.admin.dto.PaperPublishDto;
import com.zhangbo.exam.admin.dto.PaperRandomRuleSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionOptionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQueryDto;
import com.zhangbo.exam.admin.dto.PaperSaveDto;
import com.zhangbo.exam.admin.vo.PaperDetailVo;
import com.zhangbo.exam.admin.vo.PaperListItemVo;
import com.zhangbo.exam.admin.vo.PaperCopyVersionResultVo;
import com.zhangbo.exam.admin.vo.PaperPublishCheckVo;
import com.zhangbo.exam.admin.vo.PaperPublishResultVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryDetailVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryRuleCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryListItemVo;
import com.zhangbo.exam.admin.vo.PaperQuestionItemVo;
import com.zhangbo.exam.admin.vo.PaperQuestionOptionVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleItemVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleResultVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleQuestionHitVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleSummaryVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.paper.service.PaperService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminPaperController.class)
class AdminPaperControllerTests {

    private static final String AUTHORIZATION = "Bearer token-001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PaperService paperService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnPaperList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.list(any(PaperQueryDto.class))).thenReturn(
                new PageResponse<>(1, List.of(
                        new PaperListItemVo(1001L, "企业竞赛试卷A", "exam", 100, 60, "draft", 1, null)
                ))
        );

        mockMvc.perform(post("/admin/paper/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaperQueryDto("竞赛", "exam", "draft", 1, 20))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].paperName").value("企业竞赛试卷A"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldReturnPaperDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.detail(eq(1001L))).thenReturn(
                new PaperDetailVo(
                        1001L, "企业竞赛试卷A", "exam", 30, 100, 60, 1, "draft",
                        null,
                        List.of(new PaperRandomRuleItemVo(1L, 11L, "single", 10, 50, 1)),
                        List.of(new PaperQuestionItemVo(
                                3001L, "single", "题目一", 5, "安全合规", 1, 1,
                                List.of(new PaperQuestionOptionVo("A", "选项A", 1))
                        ))
                )
        );

        mockMvc.perform(get("/admin/paper/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(1001))
                .andExpect(jsonPath("$.data.rules[0].sourceBankId").value(11))
                .andExpect(jsonPath("$.data.questions[0].stem").value("题目一"))
                .andExpect(jsonPath("$.data.questions[0].options[0].optionKey").value("A"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldSavePaper() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
        when(paperService.save(any(PaperSaveDto.class))).thenReturn(1001L);

        mockMvc.perform(post("/admin/paper/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PaperSaveDto(null, "企业竞赛试卷A", "exam", 30, 100, 60)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(1001));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
    }

    @Test
    void shouldReturnPaperPublishCheckResult() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:publish");
        when(paperService.publishCheck(any(PaperPublishCheckDto.class))).thenReturn(
                new PaperPublishCheckVo(false, List.of("试卷题目不能为空"))
        );

        mockMvc.perform(post("/admin/paper/publish-check")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaperPublishCheckDto(1001L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.pass").value(false))
                .andExpect(jsonPath("$.data.errors[0]").value("试卷题目不能为空"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:publish");
    }

    @Test
    void shouldPublishPaper() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:publish");
        when(paperService.publish(any(PaperPublishDto.class))).thenReturn(
                new PaperPublishResultVo(1001L, "published", 1, "seed-1001", true)
        );

        mockMvc.perform(post("/admin/paper/publish")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaperPublishDto(1001L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.paperId").value(1001))
                .andExpect(jsonPath("$.data.publishStatus").value("published"))
                .andExpect(jsonPath("$.data.randomSeed").value("seed-1001"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:publish");
    }

    @Test
    void shouldSavePaperQuestions() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
        when(paperService.saveQuestions(any(PaperQuestionSaveDto.class))).thenReturn(2);

        mockMvc.perform(post("/admin/paper/question/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PaperQuestionSaveDto(
                                        1001L,
                                        List.of(
                                                new PaperQuestionSaveDto.QuestionItem("single", "题目一", 5, "安全合规", 1, 1, List.of()),
                                                new PaperQuestionSaveDto.QuestionItem("judge", "题目二", 5, "安全合规", 1, 2, List.of())
                                        )
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
    }

    @Test
    void shouldSavePaperQuestionOptions() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
        when(paperService.saveQuestionOptions(any(PaperQuestionOptionSaveDto.class))).thenReturn(2);

        mockMvc.perform(post("/admin/paper/question-option/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PaperQuestionOptionSaveDto(
                                        1001L,
                                        3001L,
                                        List.of(
                                                new PaperQuestionOptionSaveDto.OptionItem("A", "选项A", 1),
                                                new PaperQuestionOptionSaveDto.OptionItem("B", "选项B", 2)
                                        )
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
    }

    @Test
    void shouldSavePaperRandomRules() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
        when(paperService.saveRandomRules(any(PaperRandomRuleSaveDto.class))).thenReturn(2);

        mockMvc.perform(post("/admin/paper/random-rule/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PaperRandomRuleSaveDto(
                                        1001L,
                                        List.of(
                                                new PaperRandomRuleSaveDto.RuleItem(11L, "single", 10, 50, 1),
                                                new PaperRandomRuleSaveDto.RuleItem(12L, "multiple", 5, 50, 2)
                                        )
                                )
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:edit");
    }

    @Test
    void shouldReturnPaperRandomRuleResults() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.randomRuleResults(eq(1001L))).thenReturn(List.of(
                new PaperRandomRuleResultVo(
                        1L,
                        11L,
                        "single",
                        2,
                        10,
                        1,
                        List.of(
                                new PaperRandomRuleQuestionHitVo(3001L, 501L, "题目一", "A", "左解析一", 5, 101, List.of()),
                                new PaperRandomRuleQuestionHitVo(3002L, 502L, "题目二", "B", "左解析二", 5, 102, List.of())
                        )
                )
        ));

        mockMvc.perform(get("/admin/paper/random-rule-result/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].sourceBankId").value(11))
                .andExpect(jsonPath("$.data[0].questions[0].sourceQuestionId").value(501))
                .andExpect(jsonPath("$.data[0].questions[0].stem").value("题目一"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldReturnPaperRandomRuleReplayResults() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.replayRandomRuleResults(eq(1001L))).thenReturn(List.of(
                new PaperRandomRuleResultVo(
                        1L,
                        11L,
                        "single",
                        2,
                        10,
                        1,
                        List.of(
                                new PaperRandomRuleQuestionHitVo(null, 501L, "题目一", "A", "左解析一", 5, 1, List.of()),
                                new PaperRandomRuleQuestionHitVo(null, 502L, "题目二", "B", "左解析二", 5, 2, List.of())
                        )
                )
        ));

        mockMvc.perform(get("/admin/paper/random-rule-replay/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].sourceBankId").value(11))
                .andExpect(jsonPath("$.data[0].questions[0].sourceQuestionId").value(501))
                .andExpect(jsonPath("$.data[0].questions[0].sortNo").value(1));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldReturnPaperRandomRuleSummaries() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.randomRuleSummaries(eq(1001L))).thenReturn(List.of(
                new PaperRandomRuleSummaryVo(1L, 11L, "single", 2, 10, 2, 10, 1, "seed-1001")
        ));

        mockMvc.perform(get("/admin/paper/random-rule-summary/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].ruleId").value(1))
                .andExpect(jsonPath("$.data[0].actualQuestionCount").value(2))
                .andExpect(jsonPath("$.data[0].actualScore").value(10))
                .andExpect(jsonPath("$.data[0].randomSeed").value("seed-1001"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldReturnPaperPublishHistories() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.publishHistories(eq(1001L))).thenReturn(List.of(
                new PaperPublishHistoryListItemVo(9001L, 1001L, 1, "published", "seed-1001", java.time.LocalDateTime.of(2026, 3, 24, 10, 0))
        ));

        mockMvc.perform(get("/admin/paper/publish-history/1001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].historyId").value(9001))
                .andExpect(jsonPath("$.data[0].randomSeed").value("seed-1001"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldReturnPaperPublishHistoryDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.publishHistoryDetail(eq(9001L))).thenReturn(
                new PaperPublishHistoryDetailVo(
                        9001L,
                        1001L,
                        1,
                        "published",
                        "seed-1001",
                        java.time.LocalDateTime.of(2026, 3, 24, 10, 0),
                        List.of(new PaperRandomRuleSummaryVo(1L, 11L, "single", 2, 10, 2, 10, 1, "seed-1001")),
                        List.of(new PaperRandomRuleResultVo(
                                1L,
                                11L,
                                "single",
                                2,
                                10,
                                1,
                                List.of(
                                        new PaperRandomRuleQuestionHitVo(3001L, 501L, "题目一", "A", "左解析一", 5, 101, List.of(
                                                new PaperQuestionOptionVo("A", "左选项A", 1),
                                                new PaperQuestionOptionVo("B", "左选项B", 2)
                                        )),
                                        new PaperRandomRuleQuestionHitVo(3002L, 502L, "题目二", "B", "左解析二", 5, 102, List.of())
                                )
                        ))
                )
        );

        mockMvc.perform(get("/admin/paper/publish-history/detail/9001")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.historyId").value(9001))
                .andExpect(jsonPath("$.data.summaries[0].actualQuestionCount").value(2))
                .andExpect(jsonPath("$.data.results[0].questions[0].sourceQuestionId").value(501));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldReturnPaperPublishHistoryCompare() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
        when(paperService.publishHistoryCompare(eq(9001L), eq(9002L))).thenReturn(
                new PaperPublishHistoryCompareVo(
                        new PaperPublishHistoryListItemVo(9001L, 1001L, 1, "published", "seed-1001", java.time.LocalDateTime.of(2026, 3, 24, 10, 0)),
                        new PaperPublishHistoryListItemVo(9002L, 1001L, 2, "published", "seed-1002", java.time.LocalDateTime.of(2026, 3, 24, 11, 0)),
                        List.of(
                                new PaperPublishHistoryRuleCompareVo(
                                        1L,
                                        11L,
                                        "single",
                                        1,
                                        2,
                                        2,
                                        10,
                                        10,
                                        List.of(501L, 502L),
                                        List.of(501L, 503L),
                                        List.of(503L),
                                        List.of(502L),
                                        List.of(501L),
                                        List.of(
                                                new com.zhangbo.exam.admin.vo.PaperPublishHistoryQuestionDiffVo(
                                                        501L,
                                                        "题目一",
                                                        "题目一-改",
                                                        "A",
                                                        "C",
                                                        "左解析一",
                                                        "右解析一",
                                                        5,
                                                        6,
                                                        List.of(
                                                                new com.zhangbo.exam.admin.vo.PaperPublishHistoryQuestionOptionDiffVo(
                                                                        "A",
                                                                        "左选项A",
                                                                        "右选项A",
                                                                        true
                                                                )
                                                        ),
                                                        true
                                                )
                                        ),
                                        true
                                )
                        )
                )
        );

        mockMvc.perform(get("/admin/paper/publish-history/compare/9001/9002")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.left.historyId").value(9001))
                .andExpect(jsonPath("$.data.right.historyId").value(9002))
                .andExpect(jsonPath("$.data.ruleComparisons[0].leftSourceQuestionIds[1]").value(502))
                .andExpect(jsonPath("$.data.ruleComparisons[0].rightSourceQuestionIds[1]").value(503))
                .andExpect(jsonPath("$.data.ruleComparisons[0].addedSourceQuestionIds[0]").value(503))
                .andExpect(jsonPath("$.data.ruleComparisons[0].removedSourceQuestionIds[0]").value(502))
                .andExpect(jsonPath("$.data.ruleComparisons[0].unchangedSourceQuestionIds[0]").value(501))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].sourceQuestionId").value(501))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].leftStem").value("题目一"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].rightStem").value("题目一-改"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].leftCorrectAnswer").value("A"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].rightCorrectAnswer").value("C"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].leftAnalysis").value("左解析一"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].rightAnalysis").value("右解析一"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].optionDiffs[0].optionKey").value("A"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].optionDiffs[0].leftOptionText").value("左选项A"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].optionDiffs[0].rightOptionText").value("右选项A"))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].optionDiffs[0].optionChanged").value(true))
                .andExpect(jsonPath("$.data.ruleComparisons[0].questionDiffs[0].contentChanged").value(true))
                .andExpect(jsonPath("$.data.ruleComparisons[0].changed").value(true));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:list");
    }

    @Test
    void shouldCopyPaperVersion() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:copy");
        when(paperService.copyVersion(any(PaperCopyVersionDto.class))).thenReturn(
                new PaperCopyVersionResultVo(1001L, 2001L, 2, "draft", true)
        );

        mockMvc.perform(post("/admin/paper/copy-version")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaperCopyVersionDto(1001L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sourcePaperId").value(1001))
                .andExpect(jsonPath("$.data.newPaperId").value(2001))
                .andExpect(jsonPath("$.data.versionNo").value(2))
                .andExpect(jsonPath("$.data.publishStatus").value("draft"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "paper:copy");
    }
}
