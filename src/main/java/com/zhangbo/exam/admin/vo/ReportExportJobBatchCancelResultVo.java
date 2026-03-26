package com.zhangbo.exam.admin.vo;

import java.util.List;

public record ReportExportJobBatchCancelResultVo(
        Integer totalCount,
        Integer cancelledCount,
        Integer failedCount,
        List<BatchCancelItemVo> items
) {

    public record BatchCancelItemVo(
            Long sourceJobId,
            Boolean success,
            String jobStatus,
            String errorMessage
    ) {
    }
}
