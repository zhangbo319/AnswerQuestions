package com.zhangbo.exam.admin.vo;

import java.time.LocalDateTime;
import java.util.List;

public record PaperPublishHistoryDetailVo(
        Long historyId,
        Long paperId,
        Integer versionNo,
        String publishStatus,
        String randomSeed,
        LocalDateTime publishTime,
        List<PaperRandomRuleSummaryVo> summaries,
        List<PaperRandomRuleResultVo> results
) {
}
