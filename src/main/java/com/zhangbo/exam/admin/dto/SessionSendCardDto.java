package com.zhangbo.exam.admin.dto;

import java.util.List;

public record SessionSendCardDto(
        Long sessionId,
        List<Long> receiverUserIds
) {
}
