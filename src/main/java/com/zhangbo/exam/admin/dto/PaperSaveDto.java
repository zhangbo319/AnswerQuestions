package com.zhangbo.exam.admin.dto;

public record PaperSaveDto(
        Long id,
        String paperName,
        String paperMode,
        Integer durationMinutes,
        Integer totalScore,
        Integer passScore
) {
}
