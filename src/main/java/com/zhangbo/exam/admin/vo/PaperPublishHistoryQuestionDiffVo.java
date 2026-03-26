package com.zhangbo.exam.admin.vo;

public record PaperPublishHistoryQuestionDiffVo(
        Long sourceQuestionId,
        String leftStem,
        String rightStem,
        String leftCorrectAnswer,
        String rightCorrectAnswer,
        String leftAnalysis,
        String rightAnalysis,
        Integer leftScore,
        Integer rightScore,
        java.util.List<PaperPublishHistoryQuestionOptionDiffVo> optionDiffs,
        Boolean contentChanged
) {
}
