package com.zhangbo.exam.app.vo;

public record H5AnswerResultVo(
        Long sheetId,
        String name,
        String mobile,
        String sheetStatus,
        Integer objectiveScore,
        Integer subjectiveScore,
        Integer finalScore,
        boolean reviewPending,
        String submitTime
) {
}
