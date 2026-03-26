package com.zhangbo.exam.app.vo;

import java.util.List;

public record QuestionItemVo(
        Long paperQuestionId,
        String questionType,
        Integer sortNo,
        String stem,
        Integer score,
        boolean required,
        List<QuestionOptionVo> options,
        List<String> userAnswer
) {
}
