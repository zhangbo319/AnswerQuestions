package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminReviewController;
import com.zhangbo.exam.admin.dto.ReviewEffectiveDto;
import com.zhangbo.exam.admin.dto.ReviewHistoryQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQuestionQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQueryDto;
import com.zhangbo.exam.admin.dto.ReviewReopenDto;
import com.zhangbo.exam.admin.dto.ReviewScoreDto;
import com.zhangbo.exam.admin.vo.ReviewEffectiveResultVo;
import com.zhangbo.exam.admin.vo.ReviewDetailVo;
import com.zhangbo.exam.admin.vo.ReviewHistoryItemVo;
import com.zhangbo.exam.admin.vo.ReviewListItemVo;
import com.zhangbo.exam.admin.vo.ReviewQuestionDetailVo;
import com.zhangbo.exam.admin.vo.ReviewReopenResultVo;
import com.zhangbo.exam.admin.vo.ReviewScoreResultVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.review.service.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminReviewController.class)
class AdminReviewControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldScoreAnswerItem() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:score");
        when(reviewService.score(any(ReviewScoreDto.class)))
                .thenReturn(new ReviewScoreResultVo(3001L, 7001L, 8, "finished", false));

        mockMvc.perform(post("/admin/review/score")
                        .header("Authorization", "Bearer token-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReviewScoreDto(3001L, 10L, 8, "回答较完整", 1, true)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.answerItemId").value(3001))
                .andExpect(jsonPath("$.data.effectiveScore").value(8))
                .andExpect(jsonPath("$.data.sheetStatus").value("finished"));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:score");
    }

    @Test
    void shouldReturnReviewList() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:list");
        when(reviewService.list(any(ReviewQueryDto.class)))
                .thenReturn(new PageResponse<>(1, List.of(
                        new ReviewListItemVo(9001L, 10L, "张三", "10001", "技术部", 2, 68, "reviewing", "h5")
                )));

        mockMvc.perform(post("/admin/review/list")
                        .header("Authorization", "Bearer token-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReviewQueryDto(2001L, "pending", "张三", "h5", 1, 20))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].userName").value("张三"))
                .andExpect(jsonPath("$.data.records[0].pendingCount").value(2))
                .andExpect(jsonPath("$.data.records[0].entryType").value("h5"));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:list");
    }

    @Test
    void shouldReturnReviewHistory() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:history");
        when(reviewService.history(any(ReviewHistoryQueryDto.class)))
                .thenReturn(new PageResponse<>(1, List.of(
                        new ReviewHistoryItemVo(7001L, 10L, "评委A", 8, "回答较完整", 1, true, "2026-03-23T17:00:00")
                )));

        mockMvc.perform(post("/admin/review/history")
                        .header("Authorization", "Bearer token-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReviewHistoryQueryDto(3001L, 1, 10))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].reviewerName").value("评委A"))
                .andExpect(jsonPath("$.data.records[0].effective").value(true));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:history");
    }

    @Test
    void shouldSwitchEffectiveReviewRecord() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:score");
        when(reviewService.switchEffective(any(ReviewEffectiveDto.class)))
                .thenReturn(new ReviewEffectiveResultVo(7002L, 3001L, 9, "finished", false));

        mockMvc.perform(post("/admin/review/effective")
                        .header("Authorization", "Bearer token-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReviewEffectiveDto(7002L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.scoreRecordId").value(7002))
                .andExpect(jsonPath("$.data.effectiveScore").value(9));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:score");
    }

    @Test
    void shouldReturnReviewDetail() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:list");
        when(reviewService.detail(9001L))
                .thenReturn(new ReviewDetailVo(
                        9001L,
                        10L,
                        "张三",
                        "10001",
                        "技术部",
                        76,
                        "reviewing",
                        List.of(
                                new ReviewQuestionDetailVo(
                                        3001L,
                                        4001L,
                                        "subjective",
                                        1,
                                        "请描述你的解题思路",
                                        "[\"先分析题意\"]",
                                        8,
                                        8,
                                        false,
                                        "回答较完整",
                                        2,
                                        3
                                )
                        )
                ));

        mockMvc.perform(get("/admin/review/detail/9001")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9001))
                .andExpect(jsonPath("$.data.userName").value("张三"))
                .andExpect(jsonPath("$.data.questions[0].answerItemId").value(3001))
                .andExpect(jsonPath("$.data.questions[0].latestCommentText").value("回答较完整"))
                .andExpect(jsonPath("$.data.questions[0].currentReviewRound").value(2))
                .andExpect(jsonPath("$.data.questions[0].historyCount").value(3))
                .andExpect(jsonPath("$.data.questions[0].reviewPending").value(false));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:list");
    }

    @Test
    void shouldReturnReviewQuestionPage() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:list");
        when(reviewService.questionPage(any(ReviewQuestionQueryDto.class)))
                .thenReturn(new PageResponse<>(1, List.of(
                        new ReviewQuestionDetailVo(
                                3001L,
                                4001L,
                                "subjective",
                                1,
                                "请描述你的解题思路",
                                "[\"先分析题意\"]",
                                8,
                                8,
                                false,
                                "回答较完整",
                                2,
                                3
                        )
                )));

        mockMvc.perform(post("/admin/review/question/list")
                        .header("Authorization", "Bearer token-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReviewQuestionQueryDto(9001L, 1, 10))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].answerItemId").value(3001))
                .andExpect(jsonPath("$.data.records[0].latestCommentText").value("回答较完整"))
                .andExpect(jsonPath("$.data.records[0].currentReviewRound").value(2))
                .andExpect(jsonPath("$.data.records[0].historyCount").value(3));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:list");
    }

    @Test
    void shouldReopenReviewItem() throws Exception {
        doNothing().when(adminPermissionGuard).requirePerm("Bearer token-001", "review:reopen");
        when(reviewService.reopen(any(ReviewReopenDto.class)))
                .thenReturn(new ReviewReopenResultVo(3001L, 3, "reviewing", true));

        mockMvc.perform(post("/admin/review/reopen")
                        .header("Authorization", "Bearer token-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReviewReopenDto(3001L, "需要复评"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.answerItemId").value(3001))
                .andExpect(jsonPath("$.data.nextReviewRound").value(3))
                .andExpect(jsonPath("$.data.sheetStatus").value("reviewing"));
        verify(adminPermissionGuard).requirePerm("Bearer token-001", "review:reopen");
    }
}
