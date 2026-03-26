package com.zhangbo.exam.admin.vo;

public record SessionActionResultVo(
        Long sessionId,
        String status,
        Integer manualClosedFlag,
        boolean success
) {
}
