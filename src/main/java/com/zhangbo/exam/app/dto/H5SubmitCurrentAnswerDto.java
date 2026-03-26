package com.zhangbo.exam.app.dto;

import java.util.List;

public record H5SubmitCurrentAnswerDto(
        String sessionCode,
        Long sheetId,
        Long paperQuestionId,
        String questionType,
        List<String> userAnswer
) {
}
