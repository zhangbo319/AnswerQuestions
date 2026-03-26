package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record SessionReceiverListItemVo(
        Long receiverId,
        Long userId,
        String userName,
        String employeeNo,
        String departmentName,
        String receiveStatus,
        String answerStatus,
        String cardMessageId,
        LocalDateTime receiveTime,
        String sendErrorMessage,
        Integer sendErrorCode
) {
}
