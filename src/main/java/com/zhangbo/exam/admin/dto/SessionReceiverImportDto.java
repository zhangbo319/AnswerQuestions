package com.zhangbo.exam.admin.dto;

import java.util.List;

public record SessionReceiverImportDto(
        Long sessionId,
        List<Long> userIds
) {
}
