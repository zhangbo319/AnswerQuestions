package com.zhangbo.exam.app.vo;

public record AnswerSubmitResultVo(
        Long sheetId,
        String sheetStatus,
        Integer objectiveScore,
        Integer subjectiveScore,
        Integer finalScore,
        boolean passFlag,
        boolean reviewPending
) {
}
