package com.zhangbo.exam.admin.dto;

public record QuestionBankQueryDto(
        String keyword,
        String bankType,
        Integer pageNo,
        Integer pageSize
) {
}
