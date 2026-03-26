package com.zhangbo.exam.admin.vo;

public record SessionDetailVo(
        Long id,
        Long paperId,
        String sessionName,
        String sessionCode,
        String status,
        String bgType,
        String bgValue,
        Integer manualClosedFlag,
        Integer enableH5Entry,
        Integer enableSseTrialMode
) {
}
