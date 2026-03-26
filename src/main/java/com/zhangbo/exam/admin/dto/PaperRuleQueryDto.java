package com.zhangbo.exam.admin.dto;

public record PaperRuleQueryDto(
        Long paperId,
        Integer pageNo,
        Integer pageSize
) {
}
