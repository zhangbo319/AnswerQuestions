package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.PaperQueryDto;
import com.zhangbo.exam.admin.dto.PaperCopyVersionDto;
import com.zhangbo.exam.admin.dto.PaperPublishHistoryQueryDto;
import com.zhangbo.exam.admin.dto.PaperPublishCheckDto;
import com.zhangbo.exam.admin.dto.PaperPublishDto;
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
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.paper.service.PaperService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/paper")
public class AdminPaperController {

    private final PaperService paperService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminPaperController(PaperService paperService,
                                AdminPermissionGuard adminPermissionGuard) {
        this.paperService = paperService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<PaperListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                           @RequestBody PaperQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.list(queryDto));
    }

    @GetMapping("/{paperId}")
    public ApiResponse<PaperDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                             @PathVariable Long paperId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.detail(paperId));
    }

    @PostMapping("/question/list")
    public ApiResponse<PageResponse<PaperQuestionItemVo>> questionList(@RequestHeader("Authorization") String authorization,
                                                                       @RequestBody PaperQuestionQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.listQuestions(queryDto));
    }

    @PostMapping("/rule/list")
    public ApiResponse<PageResponse<PaperRandomRuleItemVo>> ruleList(@RequestHeader("Authorization") String authorization,
                                                                     @RequestBody PaperRuleQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.listRules(queryDto));
    }

    @PostMapping("/save")
    public ApiResponse<Long> save(@RequestHeader("Authorization") String authorization,
                                  @RequestBody PaperSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:edit");
        return ApiResponse.success(paperService.save(saveDto));
    }

    @PostMapping("/publish-check")
    public ApiResponse<PaperPublishCheckVo> publishCheck(@RequestHeader("Authorization") String authorization,
                                                         @RequestBody PaperPublishCheckDto publishCheckDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:publish");
        return ApiResponse.success(paperService.publishCheck(publishCheckDto));
    }

    @PostMapping("/publish")
    public ApiResponse<PaperPublishResultVo> publish(@RequestHeader("Authorization") String authorization,
                                                     @RequestBody PaperPublishDto publishDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:publish");
        return ApiResponse.success(paperService.publish(publishDto));
    }

    @PostMapping("/question/save")
    public ApiResponse<Integer> saveQuestions(@RequestHeader("Authorization") String authorization,
                                              @RequestBody PaperQuestionSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:edit");
        return ApiResponse.success(paperService.saveQuestions(saveDto));
    }

    @PostMapping("/question-option/save")
    public ApiResponse<Integer> saveQuestionOptions(@RequestHeader("Authorization") String authorization,
                                                    @RequestBody PaperQuestionOptionSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:edit");
        return ApiResponse.success(paperService.saveQuestionOptions(saveDto));
    }

    @PostMapping("/random-rule/save")
    public ApiResponse<Integer> saveRandomRules(@RequestHeader("Authorization") String authorization,
                                                @RequestBody PaperRandomRuleSaveDto saveDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:edit");
        return ApiResponse.success(paperService.saveRandomRules(saveDto));
    }

    @GetMapping("/random-rule-result/{paperId}")
    public ApiResponse<java.util.List<PaperRandomRuleResultVo>> randomRuleResults(@RequestHeader("Authorization") String authorization,
                                                                                  @PathVariable Long paperId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.randomRuleResults(paperId));
    }

    @GetMapping("/random-rule-replay/{paperId}")
    public ApiResponse<java.util.List<PaperRandomRuleResultVo>> replayRandomRuleResults(@RequestHeader("Authorization") String authorization,
                                                                                        @PathVariable Long paperId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.replayRandomRuleResults(paperId));
    }

    @GetMapping("/random-rule-summary/{paperId}")
    public ApiResponse<java.util.List<PaperRandomRuleSummaryVo>> randomRuleSummaries(@RequestHeader("Authorization") String authorization,
                                                                                     @PathVariable Long paperId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.randomRuleSummaries(paperId));
    }

    @GetMapping("/publish-history/{paperId}")
    public ApiResponse<java.util.List<PaperPublishHistoryListItemVo>> publishHistories(@RequestHeader("Authorization") String authorization,
                                                                                       @PathVariable Long paperId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.publishHistories(paperId));
    }

    @PostMapping("/publish-history/list")
    public ApiResponse<PageResponse<PaperPublishHistoryListItemVo>> publishHistoryList(@RequestHeader("Authorization") String authorization,
                                                                                        @RequestBody PaperPublishHistoryQueryDto queryDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.listPublishHistories(queryDto));
    }

    @GetMapping("/publish-history/detail/{historyId}")
    public ApiResponse<PaperPublishHistoryDetailVo> publishHistoryDetail(@RequestHeader("Authorization") String authorization,
                                                                         @PathVariable Long historyId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.publishHistoryDetail(historyId));
    }

    @GetMapping("/publish-history/compare/{leftHistoryId}/{rightHistoryId}")
    public ApiResponse<PaperPublishHistoryCompareVo> publishHistoryCompare(@RequestHeader("Authorization") String authorization,
                                                                           @PathVariable Long leftHistoryId,
                                                                           @PathVariable Long rightHistoryId) {
        adminPermissionGuard.requirePerm(authorization, "paper:list");
        return ApiResponse.success(paperService.publishHistoryCompare(leftHistoryId, rightHistoryId));
    }

    @PostMapping("/copy-version")
    public ApiResponse<PaperCopyVersionResultVo> copyVersion(@RequestHeader("Authorization") String authorization,
                                                             @RequestBody PaperCopyVersionDto copyDto) {
        adminPermissionGuard.requirePerm(authorization, "paper:copy");
        return ApiResponse.success(paperService.copyVersion(copyDto));
    }
}
