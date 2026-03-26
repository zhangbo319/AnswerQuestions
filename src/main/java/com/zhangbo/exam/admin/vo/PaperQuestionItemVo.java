package com.zhangbo.exam.admin.vo;

public record PaperQuestionItemVo(
        Long id,
        String questionType,
        String stem,
        Integer score,
        String categoryName,
        Integer requiredFlag,
        Integer sortNo,
        java.util.List<PaperQuestionOptionVo> options
) {
}
