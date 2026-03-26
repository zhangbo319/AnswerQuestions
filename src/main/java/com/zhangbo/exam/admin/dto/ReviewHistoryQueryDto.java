package com.zhangbo.exam.admin.dto;

public record ReviewHistoryQueryDto(
        Long answerItemId,
        Integer pageNo,
        Integer pageSize
) {
}
