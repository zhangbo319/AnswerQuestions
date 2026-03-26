package com.zhangbo.exam.admin.vo;

public record ReviewQuestionDetailVo(
        Long answerItemId,
        Long paperQuestionId,
        String questionType,
        Integer questionSortNo,
        String stem,
        String userAnswer,
        Integer manualScore,
        Integer finalScore,
        boolean reviewPending,
        String latestCommentText,
        Integer currentReviewRound,
        Integer historyCount
) {
}
