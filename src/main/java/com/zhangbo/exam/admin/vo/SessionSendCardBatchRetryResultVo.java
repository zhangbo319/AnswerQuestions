package com.zhangbo.exam.admin.vo;

public record SessionSendCardBatchRetryResultVo(
        Integer totalCount,
        Integer successCount,
        Integer failedCount,
        String batchNo,
        boolean success,
        java.util.List<SessionSendCardBatchRetryItemVo> items
) {
}
