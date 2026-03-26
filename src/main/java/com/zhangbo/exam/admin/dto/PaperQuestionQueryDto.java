package com.zhangbo.exam.admin.dto;

public record PaperQuestionQueryDto(
        Long paperId,
        Integer pageNo,
        Integer pageSize
) {
}
