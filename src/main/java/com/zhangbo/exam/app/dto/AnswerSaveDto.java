package com.zhangbo.exam.app.dto;

import java.util.List;

public record AnswerSaveDto(
        Long sheetId,
        List<AnswerItem> answers
) {
    public record AnswerItem(
            Long paperQuestionId,
            String questionType,
            List<String> userAnswer
    ) {
    }
}
