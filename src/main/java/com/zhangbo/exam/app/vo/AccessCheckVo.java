package com.zhangbo.exam.app.vo;

public record AccessCheckVo(
        boolean allowed,
        Long sessionId,
        String paperName,
        String paperMode,
        String receiverStatus,
        String sheetStatus,
        boolean needStart
) {
}
