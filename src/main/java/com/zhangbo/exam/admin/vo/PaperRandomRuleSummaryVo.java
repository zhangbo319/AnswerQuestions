package com.zhangbo.exam.admin.vo;

public record PaperRandomRuleSummaryVo(
        Long ruleId,
        Long sourceBankId,
        String questionType,
        Integer questionCount,
        Integer expectedScore,
        Integer actualQuestionCount,
        Integer actualScore,
        Integer sortNo,
        String randomSeed
) {
}
