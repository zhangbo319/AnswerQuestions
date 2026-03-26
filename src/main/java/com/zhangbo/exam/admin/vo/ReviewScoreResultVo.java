package com.zhangbo.exam.admin.vo;

public record ReviewScoreResultVo(
        Long answerItemId,
        Long scoreRecordId,
        Integer effectiveScore,
        String sheetStatus,
        boolean reviewPending
) {
}
