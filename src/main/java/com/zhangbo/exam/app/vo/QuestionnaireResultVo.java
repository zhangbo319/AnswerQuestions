package com.zhangbo.exam.app.vo;

public record QuestionnaireResultVo(
        Long sheetId,
        String sheetStatus,
        boolean submitted,
        String submitTime
) {
}
