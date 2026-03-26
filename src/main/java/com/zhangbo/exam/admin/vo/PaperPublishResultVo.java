package com.zhangbo.exam.admin.vo;

public record PaperPublishResultVo(
        Long paperId,
        String publishStatus,
        Integer versionNo,
        String randomSeed,
        boolean success
) {
}
