package com.zhangbo.exam.admin.dto;

public record QuestionBankQuestionQueryDto(
        Long bankId,
        Integer pageNo,
        Integer pageSize
) {
}
