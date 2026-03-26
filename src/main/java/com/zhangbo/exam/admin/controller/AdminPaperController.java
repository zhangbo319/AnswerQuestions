package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.PaperQueryDto;
import com.zhangbo.exam.admin.dto.PaperCopyVersionDto;
import com.zhangbo.exam.admin.dto.PaperPublishCheckDto;
import com.zhangbo.exam.admin.dto.PaperPublishDto;
import com.zhangbo.exam.admin.dto.PaperRandomRuleSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionOptionSaveDto;
import com.zhangbo.exam.admin.dto.PaperQuestionSaveDto;
import com.zhangbo.exam.admin.dto.PaperSaveDto;
import com.zhangbo.exam.admin.vo.PaperCopyVersionResultVo;
import com.zhangbo.exam.admin.vo.PaperDetailVo;
import com.zhangbo.exam.admin.vo.PaperListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishCheckVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryCompareVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryDetailVo;
import com.zhangbo.exam.admin.vo.PaperPublishHistoryListItemVo;
import com.zhangbo.exam.admin.vo.PaperPublishResultVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleResultVo;
import com.zhangbo.exam.admin.vo.PaperRandomRuleSummaryVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.paper.service.PaperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/paper")
public class AdminPaperController {

    private final PaperService paperService;

    public AdminPaperController(PaperService paperService) {
        this.paperService = paperService;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<PaperListItemVo>> list(@RequestBody PaperQueryDto queryDto) {
        return ApiResponse.success(paperService.list(queryDto));
    }

    @GetMapping("/{paperId}")
    public ApiResponse<PaperDetailVo> detail(@PathVariable Long paperId) {
        return ApiResponse.success(paperService.detail(paperId));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestBody PaperSaveDto saveDto) {
        return ApiResponse.success(paperService.save(saveDto));
    }

    @PostMapping("/publish-check")
    public ApiResponse<PaperPublishCheckVo> publishCheck(@RequestBody PaperPublishCheckDto publishCheckDto) {
        return ApiResponse.success(paperService.publishCheck(publishCheckDto));
    }

    @PostMapping("/publish")
    public ApiResponse<PaperPublishResultVo> publish(@RequestBody PaperPublishDto publishDto) {
        return ApiResponse.success(paperService.publish(publishDto));
    }

    @PostMapping("/question/save")
    public ApiResponse<Integer> saveQuestions(@RequestBody PaperQuestionSaveDto saveDto) {
        return ApiResponse.success(paperService.saveQuestions(saveDto));
    }

    @PostMapping("/question-option/save")
    public ApiResponse<Integer> saveQuestionOptions(@RequestBody PaperQuestionOptionSaveDto saveDto) {
        return ApiResponse.success(paperService.saveQuestionOptions(saveDto));
    }

    @PostMapping("/random-rule/save")
    public ApiResponse<Integer> saveRandomRules(@RequestBody PaperRandomRuleSaveDto saveDto) {
        return ApiResponse.success(paperService.saveRandomRules(saveDto));
    }

    @GetMapping("/random-rule-result/{paperId}")
    public ApiResponse<java.util.List<PaperRandomRuleResultVo>> randomRuleResults(@PathVariable Long paperId) {
        return ApiResponse.success(paperService.randomRuleResults(paperId));
    }

    @GetMapping("/random-rule-replay/{paperId}")
    public ApiResponse<java.util.List<PaperRandomRuleResultVo>> replayRandomRuleResults(@PathVariable Long paperId) {
        return ApiResponse.success(paperService.replayRandomRuleResults(paperId));
    }

    @GetMapping("/random-rule-summary/{paperId}")
    public ApiResponse<java.util.List<PaperRandomRuleSummaryVo>> randomRuleSummaries(@PathVariable Long paperId) {
        return ApiResponse.success(paperService.randomRuleSummaries(paperId));
    }

    @GetMapping("/publish-history/{paperId}")
    public ApiResponse<java.util.List<PaperPublishHistoryListItemVo>> publishHistories(@PathVariable Long paperId) {
        return ApiResponse.success(paperService.publishHistories(paperId));
    }

    @GetMapping("/publish-history/detail/{historyId}")
    public ApiResponse<PaperPublishHistoryDetailVo> publishHistoryDetail(@PathVariable Long historyId) {
        return ApiResponse.success(paperService.publishHistoryDetail(historyId));
    }

    @GetMapping("/publish-history/compare/{leftHistoryId}/{rightHistoryId}")
    public ApiResponse<PaperPublishHistoryCompareVo> publishHistoryCompare(@PathVariable Long leftHistoryId,
                                                                           @PathVariable Long rightHistoryId) {
        return ApiResponse.success(paperService.publishHistoryCompare(leftHistoryId, rightHistoryId));
    }

    @PostMapping("/copy-version")
    public ApiResponse<PaperCopyVersionResultVo> copyVersion(@RequestBody PaperCopyVersionDto copyDto) {
        return ApiResponse.success(paperService.copyVersion(copyDto));
    }
}
