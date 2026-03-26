package com.zhangbo.exam.admin.dto;

import java.time.LocalDateTime;

public record SessionReceiverQueryDto(
        Long sessionId,
        String keyword,
        String receiveStatus,
        Long userId,
        String answerStatus,
        String sendErrorKeyword,
        Integer sendErrorCode,
        Boolean hasCardMessageId,
        LocalDateTime receiveTimeFrom,
        LocalDateTime receiveTimeTo,
        Integer pageNo,
        Integer pageSize
) {
}
