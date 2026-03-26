package com.zhangbo.exam.admin.dto;

import java.util.List;

public record PaperQuestionSaveDto(
        Long paperId,
        List<QuestionItem> questions
) {

    public record QuestionItem(
            String questionType,
            String stem,
            Integer score,
            String categoryName,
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
