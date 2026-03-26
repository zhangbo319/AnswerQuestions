package com.zhangbo.exam.admin.vo;

public record SessionListItemVo(
        Long id,
        String sessionName,
        String sessionCode,
        String status,
        String paperName,
        Integer manualClosedFlag,
        Integer enableH5Entry,
        Integer enableSseTrialMode
) {
}
