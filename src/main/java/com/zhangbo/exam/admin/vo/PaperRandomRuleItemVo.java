package com.zhangbo.exam.admin.vo;

public record PaperRandomRuleItemVo(
        Long id,
        Long sourceBankId,
        String questionType,
        Integer questionCount,
        Integer expectedScore,
        Integer sortNo
) {
}
