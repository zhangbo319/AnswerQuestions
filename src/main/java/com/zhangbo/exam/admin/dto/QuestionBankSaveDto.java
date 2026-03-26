package com.zhangbo.exam.admin.dto;

public record QuestionBankSaveDto(
        Long id,
        String bankName,
        String bankType,
        String sourceType,
        Integer status
) {
}
