package com.zhangbo.exam.admin.vo;

import java.util.List;

public record ImportJobBatchRetryResultVo(
        Integer totalCount,
        Integer submittedCount,
        Integer failedCount,
        List<BatchRetryItemVo> items
) {

    public record BatchRetryItemVo(
            Long sourceJobId,
            Long newJobId,
            Boolean success,
            String jobStatus,
            String errorMessage
    ) {
    }
}
