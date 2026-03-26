package com.zhangbo.exam.admin.dto;

import java.util.List;

public record SessionSendCardBatchRetryDto(
        List<Long> receiverIds
) {
}
