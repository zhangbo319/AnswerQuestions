package com.zhangbo.exam.admin.vo;

public record SessionSendCardRetryResultVo(
        Long sessionId,
        Long receiverId,
        String receiveStatus,
        String cardMessageId,
        Integer errorCode,
        String batchNo,
        boolean success
) {
}
