package com.zhangbo.exam.admin.vo;

import java.util.List;

public record PaperDetailVo(
        Long id,
        String paperName,
        String paperMode,
        Integer durationMinutes,
        Integer totalScore,
        Integer passScore,
        Integer versionNo,
        String publishStatus,
        String randomSeed,
        List<PaperRandomRuleItemVo> rules,
        List<PaperQuestionItemVo> questions
) {
}
