package com.zhangbo.exam.app.vo;

import java.util.List;

public record StartExamVo(
        Long sheetId,
        String startTime,
        String deadlineTime,
        Integer durationMinutes,
        String paperMode,
        List<QuestionItemVo> questions
) {
}
