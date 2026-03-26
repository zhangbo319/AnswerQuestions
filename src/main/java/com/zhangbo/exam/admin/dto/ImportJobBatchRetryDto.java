package com.zhangbo.exam.admin.dto;

import java.util.List;

public record ImportJobBatchRetryDto(
        List<Long> jobIds
) {
}
