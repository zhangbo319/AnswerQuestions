package com.zhangbo.exam.app.vo;

public record H5ConfirmNextVo(
        Long sheetId,
        Integer currentQuestionIndex,
        boolean hasNextQuestion,
        boolean finished
) {
}
