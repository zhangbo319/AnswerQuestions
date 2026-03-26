package com.zhangbo.exam.admin.vo;

public record SessionSendCardBatchRetryItemVo(
        Long receiverId,
        boolean success,
        String receiveStatus,
        String cardMessageId,
        String errorMessage,
        Integer errorCode
) {
}
