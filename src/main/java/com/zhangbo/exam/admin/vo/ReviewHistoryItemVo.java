package com.zhangbo.exam.admin.vo;

public record ReviewHistoryItemVo(
        Long scoreRecordId,
        Long reviewerId,
        String reviewerName,
        Integer score,
        String commentText,
        Integer reviewRound,
        boolean effective,
        String scoredAt
) {
}
