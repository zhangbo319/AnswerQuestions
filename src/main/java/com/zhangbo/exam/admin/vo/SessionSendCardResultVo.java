package com.zhangbo.exam.admin.vo;

public record SessionSendCardResultVo(
        Long sessionId,
        Integer sentCount,
        Integer totalCount,
        String batchNo,
        boolean success
) {
}
