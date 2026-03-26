package com.zhangbo.exam.admin.vo;

import java.util.List;

public record PaperPublishHistoryRuleCompareVo(
        Long ruleId,
        Long sourceBankId,
        String questionType,
        Integer sortNo,
        Integer leftActualQuestionCount,
        Integer rightActualQuestionCount,
        Integer leftActualScore,
        Integer rightActualScore,
        List<Long> leftSourceQuestionIds,
        List<Long> rightSourceQuestionIds,
        List<Long> addedSourceQuestionIds,
        List<Long> removedSourceQuestionIds,
        List<Long> unchangedSourceQuestionIds,
        List<PaperPublishHistoryQuestionDiffVo> questionDiffs,
        Boolean changed
) {
}
