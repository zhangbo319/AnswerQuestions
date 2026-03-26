package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;

public record PaperPublishHistoryListItemVo(
        Long historyId,
        Long paperId,
        Integer versionNo,
        String publishStatus,
        String randomSeed,
        LocalDateTime publishTime
) {
}
