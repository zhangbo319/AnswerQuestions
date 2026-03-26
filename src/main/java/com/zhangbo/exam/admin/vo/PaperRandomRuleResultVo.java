package com.zhangbo.exam.admin.vo;

import java.util.List;

public record PaperRandomRuleResultVo(
        Long ruleId,
        Long sourceBankId,
        String questionType,
        Integer questionCount,
        Integer expectedScore,
        Integer sortNo,
        List<PaperRandomRuleQuestionHitVo> questions
) {
}
