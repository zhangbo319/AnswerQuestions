package com.zhangbo.exam.domain.review.service;

import com.zhangbo.exam.admin.dto.ReviewQueryDto;
import com.zhangbo.exam.admin.vo.ReviewListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.answer.entity.AnswerItemEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerSheetEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.review.entity.SubjectiveScoreRecordEntity;
import com.zhangbo.exam.domain.review.mapper.SubjectiveScoreRecordMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewQueryServiceImplTests {

    @Mock
    private AnswerItemMapper answerItemMapper;

    @Mock
    private AnswerSheetMapper answerSheetMapper;

    @Mock
    private SubjectiveScoreRecordMapper subjectiveScoreRecordMapper;

    @Mock
    private FeishuUserMapper feishuUserMapper;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    void shouldReturnPendingReviewListBySession() {
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(
                buildSheet(9001L, 2001L, 10L, "reviewing", 68, "h5"),
                buildSheet(9002L, 2001L, 11L, "finished", 80, "feishu")
        ));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(
                buildAnswerItem(3001L, 9001L, "subjective"),
                buildAnswerItem(3002L, 9001L, "blank"),
                buildAnswerItem(3003L, 9002L, "subjective")
        ));
        when(subjectiveScoreRecordMapper.selectList(any())).thenReturn(List.of(
                buildEffectiveRecord(3002L, 6),
                buildEffectiveRecord(3003L, 10)
        ));
        when(feishuUserMapper.selectBatchIds(List.of(10L, 11L))).thenReturn(List.of(
                buildUser(10L, "张三"),
                buildUser(11L, "李四")
        ));

        PageResponse<ReviewListItemVo> result = reviewService.list(new ReviewQueryDto(2001L, "pending", "张", "h5", 1, 20));

        assertEquals(1, result.getTotal());
        assertEquals("张三", result.getRecords().get(0).userName());
        assertEquals(1, result.getRecords().get(0).pendingCount());
        assertEquals("reviewing", result.getRecords().get(0).sheetStatus());
        assertEquals("h5", result.getRecords().get(0).entryType());
    }

    @Test
    void shouldReturnFinishedReviewList() {
        when(answerSheetMapper.selectList(any())).thenReturn(List.of(buildSheet(9002L, 2001L, 11L, "finished", 80, "feishu")));
        when(answerItemMapper.selectList(any())).thenReturn(List.of(buildAnswerItem(3003L, 9002L, "subjective")));
        when(subjectiveScoreRecordMapper.selectList(any())).thenReturn(List.of(buildEffectiveRecord(3003L, 10)));
        when(feishuUserMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(buildUser(11L, "李四")));

        PageResponse<ReviewListItemVo> result = reviewService.list(new ReviewQueryDto(2001L, "finished", null, "feishu", 1, 20));

        assertEquals(1, result.getTotal());
        assertEquals(0, result.getRecords().get(0).pendingCount());
        assertTrue(result.getRecords().get(0).finalScore() >= 0);
        assertEquals("feishu", result.getRecords().get(0).entryType());
    }

    private AnswerSheetEntity buildSheet(Long id, Long sessionId, Long userId, String sheetStatus, int finalScore, String entryType) {
        AnswerSheetEntity entity = new AnswerSheetEntity();
        entity.setId(id);
        entity.setSessionId(sessionId);
        entity.setUserId(userId);
        entity.setSheetStatus(sheetStatus);
        entity.setFinalScore(finalScore);
        entity.setEntryType(entryType);
        return entity;
    }

    private AnswerItemEntity buildAnswerItem(Long id, Long sheetId, String questionType) {
        AnswerItemEntity entity = new AnswerItemEntity();
        entity.setId(id);
        entity.setSheetId(sheetId);
        entity.setQuestionType(questionType);
        return entity;
    }

    private SubjectiveScoreRecordEntity buildEffectiveRecord(Long answerItemId, int score) {
        SubjectiveScoreRecordEntity entity = new SubjectiveScoreRecordEntity();
        entity.setId(answerItemId + 1000);
        entity.setAnswerItemId(answerItemId);
        entity.setScore(score);
        entity.setEffectiveFlag(1);
        return entity;
    }

    private FeishuUserEntity buildUser(Long id, String name) {
        FeishuUserEntity entity = new FeishuUserEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setEmployeeNo("1000" + id);
        entity.setPrimaryDepartmentName("技术部");
        return entity;
    }
}
