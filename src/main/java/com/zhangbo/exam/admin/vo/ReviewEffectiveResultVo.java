package com.zhangbo.exam.admin.vo;

public record ReviewEffectiveResultVo(
        Long scoreRecordId,
        Long answerItemId,
        Integer effectiveScore,
        String sheetStatus,
        boolean reviewPending
) {
}
