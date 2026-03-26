package com.zhangbo.exam.domain.paper.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.PaperCopyVersionDto;
import com.zhangbo.exam.admin.dto.PaperPublishCheckDto;
import com.zhangbo.exam.admin.dto.PaperPublishDto;
import com.zhangbo.exam.admin.dto.PaperRandomRuleSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionOptionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQueryDto;
import com.zhangbo.exam.admin.dto.PaperSaveDto;
import com.zhangbo.exam.admin.vo.PaperDetailVo;
import com.zhangbo.exam.admin.vo.PaperCopyVersionResultVo;
import com.zhangbo.exam.admin.vo.PaperListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishCheckVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishResultVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryDetailVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryListItemVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleItemVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleResultVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleSummaryVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.common.exception.BizException;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperRuleEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionOptionEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperPublishHistoryEntity;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperPublishHistoryMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperRuleMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionOptionMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.question.entity.QuestionItemEntity;
import com.zhangbo.exam.domain.question.entity.QuestionOptionEntity;
import com.zhangbo.exam.domain.question.mapper.QuestionItemMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionOptionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaperServiceImplTests {

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Mock
    private ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper;

    @Mock
    private ExamPaperRuleMapper examPaperRuleMapper;

    @Mock
    private ExamPaperPublishHistoryMapper examPaperPublishHistoryMapper;

    @Mock
    private QuestionItemMapper questionItemMapper;

    @Mock
    private QuestionOptionMapper questionOptionMapper;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @InjectMocks
    private PaperServiceImpl paperService;

    @Test
    void shouldReturnPaperList() {
        Page<ExamPaperEntity> page = new Page<>(1, 20);
        page.setRecords(List.of(buildPaper(1001L, "企业竞赛试卷A", "draft")));
        page.setTotal(1);
        when(examPaperMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResponse<PaperListItemVo> result = paperService.list(new PaperQueryDto("竞赛", "exam", "draft", 1, 20));

        assertEquals(1, result.getTotal());
        assertEquals("企业竞赛试卷A", result.getRecords().get(0).paperName());
    }

    @Test
    void shouldReturnPaperDetailWithQuestions() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildQuestion(3001L, 1001L, "single", "题目一")
        ));
        when(examPaperQuestionOptionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildOption(3001L, "A", "选项A", 1)
        ));

        PaperDetailVo result = paperService.detail(1001L);

        assertEquals(1001L, result.id());
        assertEquals(0, result.rules().size());
        assertEquals(1, result.questions().size());
        assertEquals("题目一", result.questions().get(0).stem());
        assertEquals(1, result.questions().get(0).options().size());
        assertEquals("A", result.questions().get(0).options().get(0).optionKey());
    }

    @Test
    void shouldReturnPaperDetailWithRandomRules() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 10, 50, 1)
        ));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        PaperDetailVo result = paperService.detail(1001L);

        assertEquals(1, result.rules().size());
        PaperRandomRuleItemVo rule = result.rules().get(0);
        assertEquals(11L, rule.sourceBankId());
        assertEquals("single", rule.questionType());
        assertEquals(10, rule.questionCount());
    }

    @Test
    void shouldReturnRandomRuleResultsWithMatchedQuestions() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 10, 1)
        ));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildQuestionWithSourceAndRule(3001L, 1001L, 501L, 1L, "single", "题目一", 101),
                buildQuestionWithSourceAndRule(3002L, 1001L, 502L, 1L, "single", "题目二", 102)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 5),
                buildSourceQuestion(502L, 11L, "single", 5)
        ));

        List<PaperRandomRuleResultVo> result = paperService.randomRuleResults(1001L);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).questions().size());
        assertEquals(501L, result.get(0).questions().get(0).sourceQuestionId());
        assertEquals("题目一", result.get(0).questions().get(0).stem());
    }

    @Test
    void shouldReturnRandomRuleResultsByRuleIdWhenSourceQuestionLookupMissing() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 10, 1)
        ));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildQuestionWithSourceAndRule(3001L, 1001L, 501L, 1L, "single", "题目一", 101),
                buildQuestionWithSourceAndRule(3002L, 1001L, 502L, 1L, "single", "题目二", 102)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<PaperRandomRuleResultVo> result = paperService.randomRuleResults(1001L);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).questions().size());
        assertEquals(3001L, result.get(0).questions().get(0).paperQuestionId());
    }

    @Test
    void shouldReplayRandomRuleResultsByPersistedSeed() {
        ExamPaperEntity paper = buildPaper(1001L, "企业竞赛试卷A", "published");
        paper.setRandomSeed("12345");
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 10, 1)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 5),
                buildSourceQuestion(502L, 11L, "single", 5),
                buildSourceQuestion(503L, 11L, "single", 5)
        ));

        List<PaperRandomRuleResultVo> result = paperService.replayRandomRuleResults(1001L);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).questions().size());
        assertEquals(1, result.get(0).questions().get(0).sortNo());
        assertEquals(2, result.get(0).questions().get(1).sortNo());
        assertTrue(List.of(501L, 502L, 503L).contains(result.get(0).questions().get(0).sourceQuestionId()));
        assertTrue(List.of(501L, 502L, 503L).contains(result.get(0).questions().get(1).sourceQuestionId()));
    }

    @Test
    void shouldReturnRandomRuleSummaries() {
        ExamPaperEntity paper = buildPaper(1001L, "企业竞赛试卷A", "published");
        paper.setRandomSeed("seed-1001");
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 10, 1)
        ));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildQuestionWithSourceAndRule(3001L, 1001L, 501L, 1L, "single", "题目一", 101),
                buildQuestionWithSourceAndRule(3002L, 1001L, 502L, 1L, "single", "题目二", 102)
        ));

        List<PaperRandomRuleSummaryVo> result = paperService.randomRuleSummaries(1001L);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).actualQuestionCount());
        assertEquals(10, result.get(0).actualScore());
        assertEquals("seed-1001", result.get(0).randomSeed());
    }

    @Test
    void shouldPersistPublishHistoryWhenPublishingPaper() {
        ExamPaperEntity paper = buildPaper(1001L, "企业竞赛试卷A", "draft");
        paper.setTotalScore(10);
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 10, 1)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 5),
                buildSourceQuestion(502L, 11L, "single", 5)
        ));
        when(questionOptionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(
                List.of(buildSourceOption(501L, "A", "选项A1", 1)),
                List.of(buildSourceOption(502L, "A", "选项A2", 1))
        );
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(
                List.of(),
                List.of(
                        buildQuestionWithSourceAndRule(4001L, 1001L, 501L, 1L, "single", "题目一", 101),
                        buildQuestionWithSourceAndRule(4002L, 1001L, 502L, 1L, "single", "题目二", 102)
                )
        );
        when(examPaperQuestionMapper.insert(any(ExamPaperQuestionEntity.class))).thenAnswer(invocation -> {
            ExamPaperQuestionEntity entity = invocation.getArgument(0);
            if (entity.getId() == null) {
                entity.setId(entity.getSourceQuestionId() + 1000);
            }
            return 1;
        });

        paperService.publish(new PaperPublishDto(1001L));

        ArgumentCaptor<ExamPaperPublishHistoryEntity> historyCaptor = ArgumentCaptor.forClass(ExamPaperPublishHistoryEntity.class);
        verify(examPaperPublishHistoryMapper).insert(historyCaptor.capture());
        assertEquals(1001L, historyCaptor.getValue().getPaperId());
        assertTrue(historyCaptor.getValue().getSummarySnapshot() != null && !historyCaptor.getValue().getSummarySnapshot().isBlank());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("paper", logCaptor.getValue().getTargetType());
        assertEquals("publish", logCaptor.getValue().getOperationType());
        assertEquals(1001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldReturnPaperPublishHistories() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));
        when(examPaperPublishHistoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildHistory(9001L, 1001L, 1, "published", "seed-1001")
        ));

        List<PaperPublishHistoryListItemVo> result = paperService.publishHistories(1001L);

        assertEquals(1, result.size());
        assertEquals(9001L, result.get(0).historyId());
        assertEquals("seed-1001", result.get(0).randomSeed());
    }

    @Test
    void shouldReturnPaperPublishHistoryDetail() {
        when(examPaperPublishHistoryMapper.selectById(9001L)).thenReturn(buildHistory(9001L, 1001L, 1, "published", "seed-1001"));

        PaperPublishHistoryDetailVo result = paperService.publishHistoryDetail(9001L);

        assertEquals(9001L, result.historyId());
        assertEquals(1, result.summaries().size());
        assertEquals(10, result.summaries().get(0).actualScore());
        assertEquals(1, result.results().size());
        assertEquals(501L, result.results().get(0).questions().get(0).sourceQuestionId());
    }

    @Test
    void shouldReturnPaperPublishHistoryCompare() {
        when(examPaperPublishHistoryMapper.selectById(9001L)).thenReturn(buildHistory(9001L, 1001L, 1, "published", "seed-1001"));
        when(examPaperPublishHistoryMapper.selectById(9002L)).thenReturn(buildHistory(
                9002L,
                1001L,
                2,
                "published",
                "seed-1002",
                "[{\"ruleId\":1,\"sourceBankId\":11,\"questionType\":\"single\",\"questionCount\":2,\"expectedScore\":10,\"actualQuestionCount\":2,\"actualScore\":10,\"sortNo\":1,\"randomSeed\":\"seed-1002\"}]",
                "[{\"ruleId\":1,\"sourceBankId\":11,\"questionType\":\"single\",\"questionCount\":2,\"expectedScore\":10,\"sortNo\":1,\"questions\":[{\"paperQuestionId\":3003,\"sourceQuestionId\":501,\"stem\":\"题目一-改\",\"correctAnswer\":\"C\",\"analysis\":\"右解析一\",\"score\":6,\"sortNo\":101,\"options\":[{\"optionKey\":\"A\",\"optionText\":\"选项A-改\",\"sortNo\":1}]},{\"paperQuestionId\":3004,\"sourceQuestionId\":503,\"stem\":\"题目三\",\"correctAnswer\":\"D\",\"analysis\":\"右解析三\",\"score\":5,\"sortNo\":102,\"options\":[]}]}]"
        ));

        PaperPublishHistoryCompareVo result = paperService.publishHistoryCompare(9001L, 9002L);

        assertEquals(9001L, result.left().historyId());
        assertEquals(9002L, result.right().historyId());
        assertEquals(1, result.ruleComparisons().size());
        assertEquals(List.of(501L), result.ruleComparisons().get(0).leftSourceQuestionIds());
        assertEquals(List.of(501L, 503L), result.ruleComparisons().get(0).rightSourceQuestionIds());
        assertEquals(List.of(503L), result.ruleComparisons().get(0).addedSourceQuestionIds());
        assertEquals(List.of(), result.ruleComparisons().get(0).removedSourceQuestionIds());
        assertEquals(List.of(501L), result.ruleComparisons().get(0).unchangedSourceQuestionIds());
        assertEquals(1, result.ruleComparisons().get(0).questionDiffs().size());
        assertEquals(501L, result.ruleComparisons().get(0).questionDiffs().get(0).sourceQuestionId());
        assertEquals("题目一", result.ruleComparisons().get(0).questionDiffs().get(0).leftStem());
        assertEquals("题目一-改", result.ruleComparisons().get(0).questionDiffs().get(0).rightStem());
        assertEquals("A", result.ruleComparisons().get(0).questionDiffs().get(0).leftCorrectAnswer());
        assertEquals("C", result.ruleComparisons().get(0).questionDiffs().get(0).rightCorrectAnswer());
        assertEquals("左解析一", result.ruleComparisons().get(0).questionDiffs().get(0).leftAnalysis());
        assertEquals("右解析一", result.ruleComparisons().get(0).questionDiffs().get(0).rightAnalysis());
        assertEquals(1, result.ruleComparisons().get(0).questionDiffs().get(0).optionDiffs().size());
        assertEquals("A", result.ruleComparisons().get(0).questionDiffs().get(0).optionDiffs().get(0).optionKey());
        assertEquals("选项A", result.ruleComparisons().get(0).questionDiffs().get(0).optionDiffs().get(0).leftOptionText());
        assertEquals("选项A-改", result.ruleComparisons().get(0).questionDiffs().get(0).optionDiffs().get(0).rightOptionText());
        assertTrue(result.ruleComparisons().get(0).questionDiffs().get(0).optionDiffs().get(0).optionChanged());
        assertTrue(result.ruleComparisons().get(0).questionDiffs().get(0).contentChanged());
        assertTrue(result.ruleComparisons().get(0).changed());
    }

    @Test
    void shouldSaveNewPaperAsDraft() {
        when(examPaperMapper.insert(any(ExamPaperEntity.class))).thenAnswer(invocation -> {
            ExamPaperEntity entity = invocation.getArgument(0);
            entity.setId(1001L);
            return 1;
        });

        Long result = paperService.save(new PaperSaveDto(null, "企业竞赛试卷A", "exam", 30, 100, 60));

        assertEquals(1001L, result);
        ArgumentCaptor<ExamPaperEntity> captor = ArgumentCaptor.forClass(ExamPaperEntity.class);
        verify(examPaperMapper).insert(captor.capture());
        assertEquals("draft", captor.getValue().getPublishStatus());
        assertEquals(1, captor.getValue().getVersionNo());
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("paper", logCaptor.getValue().getTargetType());
        assertEquals("save", logCaptor.getValue().getOperationType());
        assertEquals(1001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldRejectUpdateWhenPaperPublished() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));

        assertThrows(BizException.class, () -> paperService.save(
                new PaperSaveDto(1001L, "企业竞赛试卷A", "exam", 30, 100, 60)
        ));
    }

    @Test
    void shouldReturnPublishCheckErrorsWhenQuestionsMissing() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        PaperPublishCheckVo result = paperService.publishCheck(new PaperPublishCheckDto(1001L));

        assertFalse(result.pass());
        assertTrue(result.errors().contains("试卷题目不能为空"));
    }

    @Test
    void shouldReturnPublishCheckErrorsWhenRandomRulesInsufficient() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 10, 50, 1)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 5),
                buildSourceQuestion(502L, 11L, "single", 5)
        ));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        PaperPublishCheckVo result = paperService.publishCheck(new PaperPublishCheckDto(1001L));

        assertFalse(result.pass());
        assertTrue(result.errors().contains("题库 11 的 single 题量不足"));
    }

    @Test
    void shouldReturnPublishCheckErrorsWhenRandomRuleScoresMismatch() {
        ExamPaperEntity paper = buildPaper(1001L, "企业竞赛试卷A", "draft");
        paper.setTotalScore(100);
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 10, 40, 1)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 4),
                buildSourceQuestion(502L, 11L, "single", 4),
                buildSourceQuestion(503L, 11L, "single", 4),
                buildSourceQuestion(504L, 11L, "single", 4),
                buildSourceQuestion(505L, 11L, "single", 4),
                buildSourceQuestion(506L, 11L, "single", 4),
                buildSourceQuestion(507L, 11L, "single", 4),
                buildSourceQuestion(508L, 11L, "single", 4),
                buildSourceQuestion(509L, 11L, "single", 4),
                buildSourceQuestion(510L, 11L, "single", 4)
        ));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        PaperPublishCheckVo result = paperService.publishCheck(new PaperPublishCheckDto(1001L));

        assertFalse(result.pass());
        assertTrue(result.errors().contains("混合组卷规则总分与试卷总分不一致"));
    }

    @Test
    void shouldPublishDraftPaperWhenReady() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(buildQuestion(3001L, 1001L, "single", "题目一")));
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        PaperPublishResultVo result = paperService.publish(new PaperPublishDto(1001L));

        assertEquals(1001L, result.paperId());
        assertEquals("published", result.publishStatus());
        assertEquals(1, result.versionNo());
        assertEquals(null, result.randomSeed());
        verify(examPaperMapper).updateById(any(ExamPaperEntity.class));
    }

    @Test
    void shouldGeneratePaperSnapshotsFromRandomRulesWhenPublishing() {
        ExamPaperEntity paper = buildPaper(1001L, "企业竞赛试卷A", "draft");
        paper.setTotalScore(10);
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 10, 1)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 5),
                buildSourceQuestion(502L, 11L, "single", 5)
        ));
        when(questionOptionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(
                List.of(
                        buildSourceOption(501L, "A", "选项A1", 1),
                        buildSourceOption(501L, "B", "选项B1", 2)
                ),
                List.of(
                        buildSourceOption(502L, "A", "选项A2", 1),
                        buildSourceOption(502L, "B", "选项B2", 2)
                )
        );
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(
                List.of(),
                List.of(
                        buildQuestionWithSourceAndRule(4001L, 1001L, 501L, 1L, "single", "题库题目501", 101),
                        buildQuestionWithSourceAndRule(4002L, 1001L, 502L, 1L, "single", "题库题目502", 102)
                )
        );
        when(examPaperQuestionMapper.insert(any(ExamPaperQuestionEntity.class))).thenAnswer(invocation -> {
            ExamPaperQuestionEntity entity = invocation.getArgument(0);
            if (entity.getId() == null) {
                entity.setId(entity.getSourceQuestionId() + 1000);
            }
            return 1;
        });

        PaperPublishResultVo result = paperService.publish(new PaperPublishDto(1001L));

        assertEquals("published", result.publishStatus());
        assertTrue(result.randomSeed() != null && !result.randomSeed().isBlank());
        ArgumentCaptor<ExamPaperEntity> paperCaptor = ArgumentCaptor.forClass(ExamPaperEntity.class);
        ArgumentCaptor<ExamPaperQuestionEntity> questionCaptor = ArgumentCaptor.forClass(ExamPaperQuestionEntity.class);
        verify(examPaperMapper).updateById(paperCaptor.capture());
        assertEquals(result.randomSeed(), paperCaptor.getValue().getRandomSeed());
        verify(examPaperQuestionMapper, times(2)).insert(questionCaptor.capture());
        assertTrue(questionCaptor.getAllValues().stream().allMatch(item -> Long.valueOf(1L).equals(item.getRuleId())));
        verify(examPaperQuestionOptionMapper, times(4)).insert(any(ExamPaperQuestionOptionEntity.class));
        verify(questionOptionMapper, times(2)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void shouldRejectPublishWhenActualSelectedScoresDoNotMatchRuleExpectedScore() {
        ExamPaperEntity paper = buildPaper(1001L, "企业竞赛试卷A", "draft");
        paper.setTotalScore(11);
        when(examPaperMapper.selectById(1001L)).thenReturn(paper);
        when(examPaperRuleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRule(1L, 1001L, 11L, "single", 2, 11, 1)
        ));
        when(questionItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildSourceQuestion(501L, 11L, "single", 5),
                buildSourceQuestion(502L, 11L, "single", 5),
                buildSourceQuestion(503L, 11L, "single", 5)
        ));

        assertThrows(BizException.class, () -> paperService.publish(new PaperPublishDto(1001L)));
    }

    @Test
    void shouldReplacePaperQuestionsWhenPaperDraft() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));

        Integer result = paperService.saveQuestions(new PaperQuestionSaveDto(
                1001L,
                List.of(
                        new PaperQuestionSaveDto.QuestionItem("single", "题目一", 5, "安全合规", 1, 1, List.of()),
                        new PaperQuestionSaveDto.QuestionItem("judge", "题目二", 5, "安全合规", 1, 2, List.of())
                )
        ));

        assertEquals(2, result);
        verify(examPaperQuestionMapper).delete(any(LambdaQueryWrapper.class));
        verify(examPaperQuestionMapper, times(2)).insert(any(ExamPaperQuestionEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("paper", logCaptor.getValue().getTargetType());
        assertEquals("save_questions", logCaptor.getValue().getOperationType());
        assertEquals(1001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldRejectSaveQuestionsWhenPaperPublished() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));

        assertThrows(BizException.class, () -> paperService.saveQuestions(new PaperQuestionSaveDto(
                1001L,
                List.of(new PaperQuestionSaveDto.QuestionItem("single", "题目一", 5, "安全合规", 1, 1, List.of()))
        )));
    }

    @Test
    void shouldReplaceQuestionOptionsWhenPaperDraft() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));
        when(examPaperQuestionMapper.selectById(3001L)).thenReturn(buildQuestion(3001L, 1001L, "single", "题目一"));

        Integer result = paperService.saveQuestionOptions(new PaperQuestionOptionSaveDto(
                1001L,
                3001L,
                List.of(
                        new PaperQuestionOptionSaveDto.OptionItem("A", "选项A", 1),
                        new PaperQuestionOptionSaveDto.OptionItem("B", "选项B", 2)
                )
        ));

        assertEquals(2, result);
        verify(examPaperQuestionOptionMapper).delete(any(LambdaQueryWrapper.class));
        verify(examPaperQuestionOptionMapper, times(2)).insert(any(ExamPaperQuestionOptionEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("paper", logCaptor.getValue().getTargetType());
        assertEquals("save_question_options", logCaptor.getValue().getOperationType());
        assertEquals(1001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldReplaceRandomRulesWhenPaperDraft() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "draft"));

        Integer result = paperService.saveRandomRules(new PaperRandomRuleSaveDto(
                1001L,
                List.of(
                        new PaperRandomRuleSaveDto.RuleItem(11L, "single", 10, 50, 1),
                        new PaperRandomRuleSaveDto.RuleItem(12L, "multiple", 5, 50, 2)
                )
        ));

        assertEquals(2, result);
        verify(examPaperRuleMapper).delete(any(LambdaQueryWrapper.class));
        verify(examPaperRuleMapper, times(2)).insert(any(ExamPaperRuleEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("paper", logCaptor.getValue().getTargetType());
        assertEquals("save_random_rules", logCaptor.getValue().getOperationType());
        assertEquals(1001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldRejectSaveQuestionOptionsWhenPaperPublished() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));

        assertThrows(BizException.class, () -> paperService.saveQuestionOptions(new PaperQuestionOptionSaveDto(
                1001L,
                3001L,
                List.of(new PaperQuestionOptionSaveDto.OptionItem("A", "选项A", 1))
        )));
    }

    @Test
    void shouldRejectSaveRandomRulesWhenPaperPublished() {
        when(examPaperMapper.selectById(1001L)).thenReturn(buildPaper(1001L, "企业竞赛试卷A", "published"));

        assertThrows(BizException.class, () -> paperService.saveRandomRules(new PaperRandomRuleSaveDto(
                1001L,
                List.of(new PaperRandomRuleSaveDto.RuleItem(11L, "single", 10, 50, 1))
        )));
    }

    @Test
    void shouldCopyPaperVersionWithQuestionsAndOptions() {
        ExamPaperEntity sourcePaper = buildPaper(1001L, "企业竞赛试卷A", "published");
        when(examPaperMapper.selectById(1001L)).thenReturn(sourcePaper);
        when(examPaperQuestionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildQuestion(3001L, 1001L, "single", "题目一")
        ));
        when(examPaperQuestionOptionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildOption(3001L, "A", "选项A", 1),
                buildOption(3001L, "B", "选项B", 2)
        ));
        when(examPaperMapper.insert(any(ExamPaperEntity.class))).thenAnswer(invocation -> {
            ExamPaperEntity entity = invocation.getArgument(0);
            entity.setId(2001L);
            return 1;
        });
        when(examPaperQuestionMapper.insert(any(ExamPaperQuestionEntity.class))).thenAnswer(invocation -> {
            ExamPaperQuestionEntity entity = invocation.getArgument(0);
            entity.setId(4001L);
            return 1;
        });

        PaperCopyVersionResultVo result = paperService.copyVersion(new PaperCopyVersionDto(1001L));

        assertEquals(1001L, result.sourcePaperId());
        assertEquals(2001L, result.newPaperId());
        assertEquals(2, result.versionNo());
        assertEquals("draft", result.publishStatus());
        verify(examPaperMapper).insert(any(ExamPaperEntity.class));
        verify(examPaperQuestionMapper).insert(any(ExamPaperQuestionEntity.class));
        verify(examPaperQuestionOptionMapper, times(2)).insert(any(ExamPaperQuestionOptionEntity.class));
        verify(examPaperQuestionOptionMapper).selectList(any(LambdaQueryWrapper.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("paper", logCaptor.getValue().getTargetType());
        assertEquals("copy_version", logCaptor.getValue().getOperationType());
        assertEquals(2001L, logCaptor.getValue().getTargetId());
    }

    private ExamPaperEntity buildPaper(Long id, String name, String publishStatus) {
        ExamPaperEntity entity = new ExamPaperEntity();
        entity.setId(id);
        entity.setPaperName(name);
        entity.setPaperMode("exam");
        entity.setDurationMinutes(30);
        entity.setTotalScore(100);
        entity.setPassScore(60);
        entity.setVersionNo(1);
        entity.setPublishStatus(publishStatus);
        return entity;
    }

    private ExamPaperQuestionEntity buildQuestion(Long id, Long paperId, String questionType, String stem) {
        ExamPaperQuestionEntity entity = new ExamPaperQuestionEntity();
        entity.setId(id);
        entity.setPaperId(paperId);
        entity.setQuestionType(questionType);
        entity.setStemSnapshot(stem);
        entity.setScoreSnapshot(5);
        entity.setCategoryNameSnapshot("安全合规");
        entity.setRequiredFlag(1);
        entity.setDefaultSortNo(1);
        return entity;
    }

    private ExamPaperQuestionEntity buildQuestionWithSource(Long id,
                                                            Long paperId,
                                                            Long sourceQuestionId,
                                                            String questionType,
                                                            String stem,
                                                            Integer sortNo) {
        ExamPaperQuestionEntity entity = buildQuestion(id, paperId, questionType, stem);
        entity.setSourceQuestionId(sourceQuestionId);
        entity.setDefaultSortNo(sortNo);
        return entity;
    }

    private ExamPaperQuestionEntity buildQuestionWithSourceAndRule(Long id,
                                                                   Long paperId,
                                                                   Long sourceQuestionId,
                                                                   Long ruleId,
                                                                   String questionType,
                                                                   String stem,
                                                                   Integer sortNo) {
        ExamPaperQuestionEntity entity = buildQuestionWithSource(id, paperId, sourceQuestionId, questionType, stem, sortNo);
        entity.setRuleId(ruleId);
        return entity;
    }

    private ExamPaperQuestionOptionEntity buildOption(Long paperQuestionId, String optionKey, String optionText, Integer sortNo) {
        ExamPaperQuestionOptionEntity entity = new ExamPaperQuestionOptionEntity();
        entity.setPaperQuestionId(paperQuestionId);
        entity.setOptionKey(optionKey);
        entity.setOptionText(optionText);
        entity.setSortNo(sortNo);
        return entity;
    }

    private ExamPaperRuleEntity buildRule(Long id,
                                          Long paperId,
                                          Long sourceBankId,
                                          String questionType,
                                          Integer questionCount,
                                          Integer expectedScore,
                                          Integer sortNo) {
        ExamPaperRuleEntity entity = new ExamPaperRuleEntity();
        entity.setId(id);
        entity.setPaperId(paperId);
        entity.setSourceBankId(sourceBankId);
        entity.setQuestionType(questionType);
        entity.setQuestionCount(questionCount);
        entity.setExpectedScore(expectedScore);
        entity.setSortNo(sortNo);
        return entity;
    }

    private ExamPaperPublishHistoryEntity buildHistory(Long id,
                                                       Long paperId,
                                                       Integer versionNo,
                                                       String publishStatus,
                                                       String randomSeed) {
        return buildHistory(
                id,
                paperId,
                versionNo,
                publishStatus,
                randomSeed,
                "[{\"ruleId\":1,\"sourceBankId\":11,\"questionType\":\"single\",\"questionCount\":2,\"expectedScore\":10,\"actualQuestionCount\":2,\"actualScore\":10,\"sortNo\":1,\"randomSeed\":\"seed-1001\"}]",
                "[{\"ruleId\":1,\"sourceBankId\":11,\"questionType\":\"single\",\"questionCount\":2,\"expectedScore\":10,\"sortNo\":1,\"questions\":[{\"paperQuestionId\":3001,\"sourceQuestionId\":501,\"stem\":\"题目一\",\"correctAnswer\":\"A\",\"analysis\":\"左解析一\",\"score\":5,\"sortNo\":101,\"options\":[{\"optionKey\":\"A\",\"optionText\":\"选项A\",\"sortNo\":1}]}]}]"
        );
    }

    private ExamPaperPublishHistoryEntity buildHistory(Long id,
                                                       Long paperId,
                                                       Integer versionNo,
                                                       String publishStatus,
                                                       String randomSeed,
                                                       String summarySnapshot,
                                                       String resultSnapshot) {
        ExamPaperPublishHistoryEntity entity = new ExamPaperPublishHistoryEntity();
        entity.setId(id);
        entity.setPaperId(paperId);
        entity.setVersionNo(versionNo);
        entity.setPublishStatus(publishStatus);
        entity.setRandomSeed(randomSeed);
        entity.setPublishTime(java.time.LocalDateTime.of(2026, 3, 24, 10, 0));
        entity.setSummarySnapshot(summarySnapshot);
        entity.setResultSnapshot(resultSnapshot);
        return entity;
    }

    private QuestionItemEntity buildSourceQuestion(Long id, Long bankId, String questionType, Integer score) {
        QuestionItemEntity entity = new QuestionItemEntity();
        entity.setId(id);
        entity.setBankId(bankId);
        entity.setQuestionType(questionType);
        entity.setStem("题库题目" + id);
        entity.setCorrectAnswer("A");
        entity.setAnalysis("解析" + id);
        entity.setCategoryId(1L);
        entity.setRequiredFlag(1);
        entity.setSortNo(1);
        entity.setStatus(1);
        entity.setScore(score);
        return entity;
    }

    private QuestionOptionEntity buildSourceOption(Long questionId, String optionKey, String optionText, Integer sortNo) {
        QuestionOptionEntity entity = new QuestionOptionEntity();
        entity.setQuestionId(questionId);
        entity.setOptionKey(optionKey);
        entity.setOptionText(optionText);
        entity.setSortNo(sortNo);
        return entity;
    }
}
