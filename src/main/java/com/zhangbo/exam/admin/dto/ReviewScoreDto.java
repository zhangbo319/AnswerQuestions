package com.zhangbo.exam.admin.dto;

public record ReviewScoreDto(
        Long answerItemId,
        Long reviewerId,
        Integer score,
        String commentText,
        Integer reviewRound,
        Boolean effectiveFlag
) {
}
