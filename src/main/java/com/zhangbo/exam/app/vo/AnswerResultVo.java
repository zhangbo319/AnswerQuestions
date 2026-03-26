package com.zhangbo.exam.app.vo;

public record AnswerResultVo(
        Long sheetId,
        String sheetStatus,
        Integer objectiveScore,
        Integer subjectiveScore,
        Integer finalScore,
        boolean passFlag,
        boolean reviewPending,
        String submitTime
) {
}
