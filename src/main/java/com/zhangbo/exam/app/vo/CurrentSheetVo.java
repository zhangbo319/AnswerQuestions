package com.zhangbo.exam.app.vo;

import java.util.List;

public record CurrentSheetVo(
        Long sheetId,
        String sheetStatus,
        String startTime,
        String deadlineTime,
        String nowTime,
        List<QuestionItemVo> questions
) {
}
