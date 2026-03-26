package com.zhangbo.exam.admin.vo;

public record PaperListItemVo(
        Long id,
        String paperName,
        String paperMode,
        Integer totalScore,
        Integer passScore,
        String publishStatus,
        Integer versionNo,
        String randomSeed
) {
}
