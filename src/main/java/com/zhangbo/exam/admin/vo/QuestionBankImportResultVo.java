package com.zhangbo.exam.admin.vo;

import java.util.List;

public record QuestionBankImportResultVo(
        Long jobId,
        Long bankId,
        Integer importedCount,
        Integer totalCount,
        Integer failedCount,
        Boolean success,
        List<ImportErrorItem> errors
) {

    public record ImportErrorItem(
            Integer rowNo,
            String columnName,
            String errorMessage
    ) {
    }
}
