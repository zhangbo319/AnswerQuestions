package com.zhangbo.exam.admin.vo;

public record ReviewReopenResultVo(
        Long answerItemId,
        Integer nextReviewRound,
        String sheetStatus,
        boolean reviewPending
) {
}
