package com.zhangbo.exam.admin.dto;

import java.util.List;

public record PaperQuestionOptionSaveDto(
        Long paperId,
        Long paperQuestionId,
        List<OptionItem> options
) {

    public record OptionItem(
            String optionKey,
            String optionText,
            Integer sortNo
    ) {
    }
}
