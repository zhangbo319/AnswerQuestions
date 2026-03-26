package com.zhangbo.exam.admin.vo;

import java.util.List;

public record QuestionBankDetailVo(
        Long id,
        String bankName,
        String bankType,
        String sourceType,
        Integer status,
        List<QuestionBankQuestionItemVo> questions
) {
}
