package com.zhangbo.exam.admin.vo;

public record QuestionBankListItemVo(
        Long id,
        String bankName,
        String bankType,
        String sourceType,
        Integer status
) {
}
