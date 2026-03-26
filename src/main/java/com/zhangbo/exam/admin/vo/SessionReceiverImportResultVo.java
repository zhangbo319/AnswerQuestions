package com.zhangbo.exam.admin.vo;

public record SessionReceiverImportResultVo(
        Long sessionId,
        Integer importedCount,
        Integer totalCount,
        boolean success
) {
}
