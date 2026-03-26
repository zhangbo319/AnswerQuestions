package com.zhangbo.exam.admin.vo;

public record PaperPublishHistoryQuestionOptionDiffVo(
        String optionKey,
        String leftOptionText,
        String rightOptionText,
        Boolean optionChanged
) {
}
