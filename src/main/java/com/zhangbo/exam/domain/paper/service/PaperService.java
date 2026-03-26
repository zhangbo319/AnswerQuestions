package com.zhangbo.exam.domain.paper.service;

import com.zhangbo.exam.admin.dto.PaperCopyVersionDto;
import com.zhangbo.exam.admin.dto.PaperPublishCheckDto;
import com.zhangbo.exam.admin.dto.PaperPublishDto;
import com.zhangbo.exam.admin.dto.PaperPublishHistoryQueryDto;
import com.zhangbo.exam.admin.dto.PaperQueryDto;
import com.zhangbo.exam.admin.dto.PaperQuestionOptionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionQueryDto;
import com.zhangbo.exam.admin.dto.PaperQuestionSaveDto;
import com.zhangbo.exam.admin.dto.PaperRandomRuleSaveDto;
import com.zhangbo.exam.admin.dto.PaperRuleQueryDto;
import com.zhangbo.exam.admin.dto.PaperSaveDto;
import com.zhangbo.exam.admin.vo.PaperCopyVersionResultVo;
import com.zhangbo.exam.admin.vo.PaperDetailVo;
import com.zhangbo.exam.admin.vo.PaperListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishCheckVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryDetailVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishResultVo;
import com.zhangbo.exam.admin.vo.PaperQuestionItemVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleItemVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleResultVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleSummaryVo;
import com.zhangbo.exam.common.api.PageResponse;

import java.util.List;

public interface PaperService {

    PageResponse<PaperListItemVo> list(PaperQueryDto queryDto);

    PaperDetailVo detail(Long paperId);

    PageResponse<PaperQuestionItemVo> listQuestions(PaperQuestionQueryDto queryDto);

    PageResponse<PaperRandomRuleItemVo> listRules(PaperRuleQueryDto queryDto);

    Long save(PaperSaveDto saveDto);

    PaperPublishCheckVo publishCheck(PaperPublishCheckDto publishCheckDto);

    PaperPublishResultVo publish(PaperPublishDto publishDto);

    Integer saveQuestions(PaperQuestionSaveDto saveDto);

    Integer saveQuestionOptions(PaperQuestionOptionSaveDto saveDto);

    Integer saveRandomRules(PaperRandomRuleSaveDto saveDto);

    List<PaperRandomRuleResultVo> randomRuleResults(Long paperId);

    List<PaperRandomRuleResultVo> replayRandomRuleResults(Long paperId);

    List<PaperRandomRuleSummaryVo> randomRuleSummaries(Long paperId);

    List<PaperPublishHistoryListItemVo> publishHistories(Long paperId);

    PageResponse<PaperPublishHistoryListItemVo> listPublishHistories(PaperPublishHistoryQueryDto queryDto);

    PaperPublishHistoryDetailVo publishHistoryDetail(Long historyId);

    PaperPublishHistoryCompareVo publishHistoryCompare(Long leftHistoryId, Long rightHistoryId);

    PaperCopyVersionResultVo copyVersion(PaperCopyVersionDto copyDto);
}
