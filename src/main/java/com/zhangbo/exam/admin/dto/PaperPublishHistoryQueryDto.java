package com.zhangbo.exam.admin.dto;

public record PaperPublishHistoryQueryDto(
        Long paperId,
        Integer pageNo,
        Integer pageSize
) {
}
