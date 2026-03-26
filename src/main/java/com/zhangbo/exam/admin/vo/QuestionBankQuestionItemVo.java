package com.zhangbo.exam.admin.vo;

import java.util.List;

public record QuestionBankQuestionItemVo(
        Long id,
        String questionType,
        String stem,
        String correctAnswer,
        String analysis,
        Integer score,
        Long categoryId,
        Integer requiredFlag,
        Integer sortNo,
        List<QuestionBankQuestionOptionVo> options
) {
}
