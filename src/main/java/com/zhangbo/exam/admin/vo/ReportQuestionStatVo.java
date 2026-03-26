package com.zhangbo.exam.admin.vo;

import java.util.Map;

public record ReportQuestionStatVo(
        Long paperQuestionId,
        String questionType,
        Double correctRate,
        Double wrongRate,
        Map<String, Integer> optionDistribution
) {
}
