package com.zhangbo.exam.admin.vo;

public record ReportSubjectiveStatVo(
        Long paperQuestionId,
        String questionType,
        Integer reviewedCount,
        Integer pendingCount,
        Integer avgScore,
        Integer highestScore,
        Integer lowestScore
) {
}
