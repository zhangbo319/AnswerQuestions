package com.zhangbo.exam.app.vo;

import java.util.List;

public record H5InteractiveQuestionVo(
        Long sheetId,
        Long paperQuestionId,
        Integer questionNo,
        Integer totalQuestionCount,
        String questionType,
        String stem,
        Integer score,
        List<QuestionOptionVo> options,
        Long remainingSeconds
) {
}
