package com.zhangbo.exam.app.vo;

import java.util.List;

public record H5SubmitCurrentAnswerVo(
        Long sheetId,
        Long paperQuestionId,
        List<String> correctAnswers,
        String analysis,
        Integer score,
        boolean hasNextQuestion,
        boolean manualReviewRequired
) {
}
