package com.zhangbo.exam.admin.vo;

import java.util.List;

public record ReviewDetailVo(
        Long sheetId,
        Long userId,
        String userName,
        String employeeNo,
        String departmentName,
        Integer finalScore,
        String sheetStatus,
        List<ReviewQuestionDetailVo> questions
) {
}
