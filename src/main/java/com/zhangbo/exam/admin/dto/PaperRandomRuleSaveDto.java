package com.zhangbo.exam.admin.dto;

import java.util.List;

public record PaperRandomRuleSaveDto(
        Long paperId,
        List<RuleItem> rules
) {

    public record RuleItem(
            Long sourceBankId,
            String questionType,
            Integer questionCount,
            Integer expectedScore,
            Integer sortNo
    ) {
    }
}
