package com.zhangbo.exam.admin.controller;

import com.zhangbo.exam.admin.dto.ReviewEffectiveDto;
import com.zhangbo.exam.admin.dto.ReviewHistoryQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQuestionQueryDto;
import com.zhangbo.exam.admin.dto.ReviewQueryDto;
import com.zhangbo.exam.admin.dto.ReviewReopenDto;
import com.zhangbo.exam.admin.dto.ReviewScoreDto;
import com.zhangbo.exam.admin.vo.ReviewDetailVo;
import com.zhangbo.exam.admin.vo.ReviewEffectiveResultVo;
import com.zhangbo.exam.admin.vo.ReviewHistoryItemVo;
import com.zhangbo.exam.admin.vo.ReviewListItemVo;
import com.zhangbo.exam.admin.vo.ReviewQuestionDetailVo;
import com.zhangbo.exam.admin.vo.ReviewReopenResultVo;
import com.zhangbo.exam.admin.vo.ReviewScoreResultVo;
import com.zhangbo.exam.common.api.ApiResponse;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.review.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/review")
public class AdminReviewController {

    private final ReviewService reviewService;
    private final AdminPermissionGuard adminPermissionGuard;

    public AdminReviewController(ReviewService reviewService,
                                 AdminPermissionGuard adminPermissionGuard) {
        this.reviewService = reviewService;
        this.adminPermissionGuard = adminPermissionGuard;
    }

    @GetMapping("/detail/{sheetId}")
    public ApiResponse<ReviewDetailVo> detail(@RequestHeader("Authorization") String authorization,
                                              @PathVariable Long sheetId) {
        adminPermissionGuard.requirePerm(authorization, "review:list");
        return ApiResponse.success(reviewService.detail(sheetId));
    }

    @PostMapping("/question/list")
    public ApiResponse<PageResponse<ReviewQuestionDetailVo>> questionList(@RequestHeader("Authorization") String authorization,
                                                                          @RequestBody ReviewQuestionQueryDto reviewQuestionQueryDto) {
        adminPermissionGuard.requirePerm(authorization, "review:list");
        return ApiResponse.success(reviewService.questionPage(reviewQuestionQueryDto));
    }

    @PostMapping("/reopen")
    public ApiResponse<ReviewReopenResultVo> reopen(@RequestHeader("Authorization") String authorization,
                                                    @RequestBody ReviewReopenDto reviewReopenDto) {
        adminPermissionGuard.requirePerm(authorization, "review:reopen");
        return ApiResponse.success(reviewService.reopen(reviewReopenDto));
    }

    @PostMapping("/list")
    public ApiResponse<PageResponse<ReviewListItemVo>> list(@RequestHeader("Authorization") String authorization,
                                                            @RequestBody ReviewQueryDto reviewQueryDto) {
        adminPermissionGuard.requirePerm(authorization, "review:list");
        return ApiResponse.success(reviewService.list(reviewQueryDto));
    }

    @PostMapping("/history")
    public ApiResponse<List<ReviewHistoryItemVo>> history(@RequestHeader("Authorization") String authorization,
                                                          @RequestBody ReviewHistoryQueryDto reviewHistoryQueryDto) {
        adminPermissionGuard.requirePerm(authorization, "review:history");
        return ApiResponse.success(reviewService.history(reviewHistoryQueryDto));
    }

    @PostMapping("/effective")
    public ApiResponse<ReviewEffectiveResultVo> switchEffective(@RequestHeader("Authorization") String authorization,
                                                                @RequestBody ReviewEffectiveDto reviewEffectiveDto) {
        adminPermissionGuard.requirePerm(authorization, "review:score");
        return ApiResponse.success(reviewService.switchEffective(reviewEffectiveDto));
    }

    @PostMapping("/score")
    public ApiResponse<ReviewScoreResultVo> score(@RequestHeader("Authorization") String authorization,
                                                  @RequestBody ReviewScoreDto reviewScoreDto) {
        adminPermissionGuard.requirePerm(authorization, "review:score");
        return ApiResponse.success(reviewService.score(reviewScoreDto));
    }
}
