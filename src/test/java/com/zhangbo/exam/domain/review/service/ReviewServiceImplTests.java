package com.zhangbo.exam.domain.review.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhangbo.exam.admin.dto.ReviewEffectiveDto;
import com.zhangbo.exam.admin.dto.ReviewHistoryQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQuestionQueryDto;
import com.zhangbo.exam.admin.dto.ReviewScoreDto;
import com.zhangbo.exam.admin.dto.ReviewReopenDto;
import com.zhangbo.exam.admin.vo.ReviewDetailVo;
import com.zhangbo.exam.admin.vo.ReviewEffectiveResultVo;
import com.zhangbo.exam.admin.vo.ReviewHistoryItemVo;
import com.zhangbo.exam.admin.vo.ReviewQuestionDetailVo;
import com.zhangbo.exam.admin.vo.ReviewReopenResultVo;
import com.zhangbo.exam.admin.vo.ReviewScoreResultVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.answer.entity.AnswerItemEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerSheetEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.report.entity.ReportExportJobLogEntity;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.review.entity.SubjectiveScoreRecordEntity;
import com.zhangbo.exam.domain.review.mapper.SubjectiveScoreRecordMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTests {

    @Mock
    private AnswerItemMapper answerItemMapper;

    @Mock
    private AnswerSheetMapper answerSheetMapper;

    @Mock
    private SubjectiveScoreRecordMapper subjectiveScoreRecordMapper;

    @Mock
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @Mock
    private ExamPaperMapper examPaperMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @Mock
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    void shouldScoreManualQuestionAndFinishSheetWhenAllManualQuestionsReviewed() {
        AnswerItemEntity answerItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 0);
        AnswerSheetEntity sheet = buildSheet(9001L, "reviewing", 68);
        AnswerItemEntity manualItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 0);
        AnswerItemEntity objectiveItem = buildAnswerItem(3002L, 9001L, "single", 5, 5);

        when(answerItemMapper.selectById(3001L)).thenReturn(answerItem);
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(examPaperQuestionMapper.selectById(4001L)).thenReturn(buildPaperQuestion(4001L, 10));
        when(examPaperMapper.selectById(null)).thenReturn(null);
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(), List.of(buildEffectiveRecord(3001L, 8)));
        when(answerItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(manualItem, objectiveItem));

        ReviewScoreResultVo result = reviewService.score(new ReviewScoreDto(3001L, 10L, 8, "回答较完整", 1, true));

        assertEquals(3001L, result.answerItemId());
        assertEquals(8, result.effectiveScore());
        assertFalse(result.reviewPending());
        assertEquals("finished", result.sheetStatus());

        ArgumentCaptor<AnswerItemEntity> answerItemCaptor = ArgumentCaptor.forClass(AnswerItemEntity.class);
        verify(answerItemMapper, times(2)).updateById(answerItemCaptor.capture());
        assertEquals(8, answerItemCaptor.getValue().getManualScore());
        assertEquals(8, answerItemCaptor.getValue().getFinalScore());

        ArgumentCaptor<AnswerSheetEntity> sheetCaptor = ArgumentCaptor.forClass(AnswerSheetEntity.class);
        verify(answerSheetMapper, times(1)).updateById(sheetCaptor.capture());
        assertEquals(8, sheetCaptor.getValue().getSubjectiveScore());
        assertEquals(76, sheetCaptor.getValue().getFinalScore());
        assertEquals("finished", sheetCaptor.getValue().getSheetStatus());

        verify(subjectiveScoreRecordMapper, times(1)).insert(any(SubjectiveScoreRecordEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("review", logCaptor.getValue().getTargetType());
        assertEquals("score", logCaptor.getValue().getOperationType());
        assertEquals(3001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldKeepReviewingWhenOtherManualQuestionsRemainUnscored() {
        AnswerItemEntity answerItem = buildAnswerItem(3001L, 9001L, "blank", 0, 0);
        AnswerSheetEntity sheet = buildSheet(9001L, "reviewing", 60);
        AnswerItemEntity firstManualItem = buildAnswerItem(3001L, 9001L, "blank", 0, 0);
        AnswerItemEntity secondManualItem = buildAnswerItem(3003L, 9001L, "subjective", 0, 0);

        when(answerItemMapper.selectById(3001L)).thenReturn(answerItem);
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(examPaperQuestionMapper.selectById(4001L)).thenReturn(buildPaperQuestion(4001L, 10));
        when(examPaperMapper.selectById(null)).thenReturn(null);
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(), List.of(buildEffectiveRecord(3001L, 6)));
        when(answerItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(firstManualItem, secondManualItem));

        ReviewScoreResultVo result = reviewService.score(new ReviewScoreDto(3001L, 10L, 6, "已评分", 1, true));

        assertTrue(result.reviewPending());
        assertEquals("reviewing", result.sheetStatus());
    }

    @Test
    void shouldReturnReviewHistoryOrderedByTimeDesc() {
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRecord(7001L, 3001L, 10L, 8, 1, 0),
                buildRecord(7002L, 3001L, 11L, 9, 2, 1)
        ));
        when(feishuUserMapper.selectBatchIds(List.of(10L, 11L))).thenReturn(List.of(
                buildReviewer(10L, "评委A"),
                buildReviewer(11L, "评委B")
        ));

        PageResponse<ReviewHistoryItemVo> result = reviewService.history(new ReviewHistoryQueryDto(3001L, 1, 10));

        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());
        assertEquals(7002L, result.getRecords().get(0).scoreRecordId());
        assertEquals("评委B", result.getRecords().get(0).reviewerName());
        assertTrue(result.getRecords().get(0).effective());
    }

    @Test
    void shouldSwitchEffectiveRecordAndRecalculateSheet() {
        AnswerItemEntity answerItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 8);
        AnswerSheetEntity sheet = buildSheet(9001L, "finished", 68);
        AnswerItemEntity manualItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 8);
        when(subjectiveScoreRecordMapper.selectById(7002L)).thenReturn(buildRecord(7002L, 3001L, 11L, 9, 2, 0));
        when(answerItemMapper.selectById(3001L)).thenReturn(answerItem);
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(buildRecord(7001L, 3001L, 10L, 8, 1, 1)),
                        List.of(buildRecord(7002L, 3001L, 11L, 9, 2, 1)));
        when(answerItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(manualItem));
        when(examPaperMapper.selectById(null)).thenReturn(null);

        ReviewEffectiveResultVo result = reviewService.switchEffective(new ReviewEffectiveDto(7002L));

        assertEquals(7002L, result.scoreRecordId());
        assertEquals(9, result.effectiveScore());
        assertEquals("finished", result.sheetStatus());
        assertFalse(result.reviewPending());
        verify(subjectiveScoreRecordMapper, times(2)).updateById(any(SubjectiveScoreRecordEntity.class));
        ArgumentCaptor<ReportExportJobLogEntity> logCaptor = ArgumentCaptor.forClass(ReportExportJobLogEntity.class);
        verify(reportExportJobLogMapper).insert(logCaptor.capture());
        assertEquals("review", logCaptor.getValue().getTargetType());
        assertEquals("switch_effective", logCaptor.getValue().getOperationType());
        assertEquals(3001L, logCaptor.getValue().getTargetId());
    }

    @Test
    void shouldReturnReviewDetailWithManualQuestionsOnly() {
        AnswerSheetEntity sheet = buildSheet(9001L, "reviewing", 68);
        sheet.setUserId(10L);
        sheet.setFinalScore(76);

        AnswerItemEntity subjectiveItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 8);
        subjectiveItem.setQuestionSortNo(1);
        subjectiveItem.setUserAnswer("[\"先分析题意\"]");

        AnswerItemEntity blankItem = buildAnswerItem(3003L, 9001L, "blank", 0, 0);
        blankItem.setQuestionSortNo(2);
        blankItem.setUserAnswer("[\"核心结论\"]");

        AnswerItemEntity objectiveItem = buildAnswerItem(3002L, 9001L, "single", 5, 0);
        objectiveItem.setQuestionSortNo(3);

        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(answerItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(subjectiveItem, blankItem, objectiveItem));
        when(examPaperQuestionMapper.selectBatchIds(List.of(4001L, 4003L))).thenReturn(List.of(
                buildPaperQuestion(4001L, 10, "请描述你的解题思路"),
                buildPaperQuestion(4003L, 10, "请补全关键结论")
        ));
        when(feishuUserMapper.selectById(10L)).thenReturn(buildReviewer(10L, "张三"));
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRecord(7001L, 3001L, 10L, 7, 1, 0),
                buildRecord(7002L, 3001L, 11L, 8, 2, 1)
        ));

        ReviewDetailVo result = reviewService.detail(9001L);

        assertEquals(9001L, result.sheetId());
        assertEquals("张三", result.userName());
        assertEquals(2, result.questions().size());
        ReviewQuestionDetailVo firstQuestion = result.questions().get(0);
        assertEquals(3001L, firstQuestion.answerItemId());
        assertEquals("请描述你的解题思路", firstQuestion.stem());
        assertFalse(firstQuestion.reviewPending());
        assertEquals("评语2", firstQuestion.latestCommentText());
        assertEquals(2, firstQuestion.currentReviewRound());
        assertEquals(2, firstQuestion.historyCount());
        ReviewQuestionDetailVo secondQuestion = result.questions().get(1);
        assertEquals(3003L, secondQuestion.answerItemId());
        assertTrue(secondQuestion.reviewPending());
        assertEquals(0, secondQuestion.historyCount());
    }

    @Test
    void shouldReturnReviewQuestionPage() {
        AnswerSheetEntity sheet = buildSheet(9001L, "reviewing", 68);
        sheet.setUserId(10L);
        sheet.setFinalScore(76);

        AnswerItemEntity subjectiveItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 8);
        subjectiveItem.setQuestionSortNo(1);
        subjectiveItem.setUserAnswer("[\"先分析题意\"]");

        AnswerItemEntity blankItem = buildAnswerItem(3003L, 9001L, "blank", 0, 0);
        blankItem.setQuestionSortNo(2);
        blankItem.setUserAnswer("[\"核心结论\"]");

        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(answerItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(subjectiveItem, blankItem));
        when(examPaperQuestionMapper.selectBatchIds(List.of(4001L, 4003L))).thenReturn(List.of(
                buildPaperQuestion(4001L, 10, "请描述你的解题思路"),
                buildPaperQuestion(4003L, 10, "请补全关键结论")
        ));
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                buildRecord(7001L, 3001L, 10L, 7, 1, 0),
                buildRecord(7002L, 3001L, 11L, 8, 2, 1)
        ));

        var result = reviewService.questionPage(new ReviewQuestionQueryDto(9001L, 2, 1));

        assertEquals(2, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals(3003L, result.getRecords().get(0).answerItemId());
        assertTrue(result.getRecords().get(0).reviewPending());
        assertEquals(0, result.getRecords().get(0).currentReviewRound());
    }

    @Test
    void shouldReopenReviewItemAndReturnNextRound() {
        AnswerItemEntity answerItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 8);
        AnswerSheetEntity sheet = buildSheet(9001L, "finished", 68);
        sheet.setFinalScore(76);
        AnswerItemEntity manualItem = buildAnswerItem(3001L, 9001L, "subjective", 0, 8);

        when(answerItemMapper.selectById(3001L)).thenReturn(answerItem);
        when(answerSheetMapper.selectById(9001L)).thenReturn(sheet);
        when(answerItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(manualItem));
        when(subjectiveScoreRecordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(
                List.of(
                        buildRecord(7001L, 3001L, 10L, 8, 1, 1),
                        buildRecord(7002L, 3001L, 11L, 9, 2, 0)
                ),
                List.of()
        );
        when(examPaperMapper.selectById(null)).thenReturn(null);

        ReviewReopenResultVo result = reviewService.reopen(new ReviewReopenDto(3001L, "需要复评"));

        assertEquals(3001L, result.answerItemId());
        assertEquals(3, result.nextReviewRound());
        assertEquals("reviewing", result.sheetStatus());
        assertTrue(result.reviewPending());

        ArgumentCaptor<AnswerItemEntity> answerItemCaptor = ArgumentCaptor.forClass(AnswerItemEntity.class);
        verify(answerItemMapper).updateById(answerItemCaptor.capture());
        assertEquals(0, answerItemCaptor.getValue().getManualScore());
        assertEquals(0, answerItemCaptor.getValue().getFinalScore());
    }

    private AnswerItemEntity buildAnswerItem(Long id, Long sheetId, String questionType, int autoScore, int manualScore) {
        AnswerItemEntity entity = new AnswerItemEntity();
        entity.setId(id);
        entity.setSheetId(sheetId);
        entity.setPaperQuestionId(4001L + (id - 3001L));
        entity.setQuestionType(questionType);
        entity.setAutoScore(autoScore);
        entity.setManualScore(manualScore);
        entity.setFinalScore(autoScore + manualScore);
        return entity;
    }

    private AnswerSheetEntity buildSheet(Long id, String sheetStatus, int objectiveScore) {
        AnswerSheetEntity entity = new AnswerSheetEntity();
        entity.setId(id);
        entity.setSheetStatus(sheetStatus);
        entity.setObjectiveScore(objectiveScore);
        entity.setSubjectiveScore(0);
        entity.setFinalScore(objectiveScore);
        entity.setPassFlag(1);
        return entity;
    }

    private ExamPaperQuestionEntity buildPaperQuestion(Long id, int score) {
        ExamPaperQuestionEntity entity = new ExamPaperQuestionEntity();
        entity.setId(id);
        entity.setScoreSnapshot(score);
        return entity;
    }

    private ExamPaperQuestionEntity buildPaperQuestion(Long id, int score, String stem) {
        ExamPaperQuestionEntity entity = buildPaperQuestion(id, score);
        entity.setStemSnapshot(stem);
        return entity;
    }

    private SubjectiveScoreRecordEntity buildEffectiveRecord(Long answerItemId, int score) {
        SubjectiveScoreRecordEntity entity = new SubjectiveScoreRecordEntity();
        entity.setId(7001L);
        entity.setAnswerItemId(answerItemId);
        entity.setScore(score);
        entity.setEffectiveFlag(1);
        return entity;
    }

    private SubjectiveScoreRecordEntity buildRecord(Long id, Long answerItemId, Long reviewerId, int score, int reviewRound, int effectiveFlag) {
        SubjectiveScoreRecordEntity entity = new SubjectiveScoreRecordEntity();
        entity.setId(id);
        entity.setAnswerItemId(answerItemId);
        entity.setReviewerId(reviewerId);
        entity.setScore(score);
        entity.setCommentText("评语" + reviewRound);
        entity.setReviewRound(reviewRound);
        entity.setEffectiveFlag(effectiveFlag);
        entity.setScoredAt(java.time.LocalDateTime.of(2026, 3, 23, 17, reviewRound, 0));
        return entity;
    }

    private FeishuUserEntity buildReviewer(Long id, String name) {
        FeishuUserEntity entity = new FeishuUserEntity();
        entity.setId(id);
        entity.setName(name);
        return entity;
    }
}
