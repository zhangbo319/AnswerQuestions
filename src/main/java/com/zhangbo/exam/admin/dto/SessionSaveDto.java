package com.zhangbo.exam.admin.dto;

public record SessionSaveDto(
        Long id,
        Long paperId,
        String sessionName,
        String bgType,
        String bgValue
) {
}
