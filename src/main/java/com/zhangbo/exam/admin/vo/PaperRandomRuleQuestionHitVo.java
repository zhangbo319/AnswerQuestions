package com.zhangbo.exam.admin.vo;

public record PaperRandomRuleQuestionHitVo(
        Long paperQuestionId,
        Long sourceQuestionId,
        String stem,
        String correctAnswer,
        String analysis,
        Integer score,
        Integer sortNo,
        java.util.List<PaperQuestionOptionVo> options
) {
}
