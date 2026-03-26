package com.zhangbo.exam.admin.vo;

public record ReportSummaryVo(
        Long sessionId,
        String paperName,
        Integer receiverCount,
        Integer submittedCount,
        Integer passCount,
        Integer failCount,
        Integer highestScore,
        Integer lowestScore,
        Integer avgScore
) {
}
