package com.zhangbo.exam.admin.vo;

public record ReviewListItemVo(
        Long sheetId,
        Long userId,
        String userName,
        String employeeNo,
        String departmentName,
        Integer pendingCount,
        Integer finalScore,
        String sheetStatus,
        String entryType
) {
}
