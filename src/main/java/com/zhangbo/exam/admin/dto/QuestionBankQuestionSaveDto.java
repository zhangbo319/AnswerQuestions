package com.zhangbo.exam.admin.dto;

import java.util.List;

public record QuestionBankQuestionSaveDto(
        Long bankId,
        List<QuestionItem> questions
) {

    public record QuestionItem(
            String questionType,
            String stem,
            String correctAnswer,
            String analysis,
            Integer score,
            Long categoryId,
            Integer requiredFlag,
            Integer sortNo,
            List<OptionItem> options
    ) {
    }

    public record OptionItem(
            String optionKey,
            String optionText,
            Integer sortNo
    ) {
    }
}
