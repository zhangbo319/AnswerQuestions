package com.zhangbo.exam.admin.dto;

public record ReviewQuestionQueryDto(
        Long sheetId,
        Integer pageNo,
        Integer pageSize
) {
}
