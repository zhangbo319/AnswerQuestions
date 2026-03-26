package com.zhangbo.exam.admin.vo;

public record PaperCopyVersionResultVo(
        Long sourcePaperId,
        Long newPaperId,
        Integer versionNo,
        String publishStatus,
        boolean success
) {
}
