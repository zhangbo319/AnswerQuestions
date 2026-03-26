package com.zhangbo.exam.admin.vo;

import java.util.List;

public record PaperPublishHistoryCompareVo(
        PaperPublishHistoryListItemVo left,
        PaperPublishHistoryListItemVo right,
        List<PaperPublishHistoryRuleCompareVo> ruleComparisons
) {
}
