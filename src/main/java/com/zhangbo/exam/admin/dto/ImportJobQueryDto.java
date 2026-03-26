package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record ImportJobQueryDto(
        String keyword,
        String bankName,
        String jobStatus,
        String bankType,
        LocalDateTime startedAtFrom,
        LocalDateTime startedAtTo,
        Integer pageNo,
        Integer pageSize
) {
}
