package com.zhangbo.exam.app.vo;

public record H5StartAnswerVo(
        Long sheetId,
        String name,
        String mobile,
        String startTime,
        String deadlineTime,
        boolean interactiveMode
) {
}
