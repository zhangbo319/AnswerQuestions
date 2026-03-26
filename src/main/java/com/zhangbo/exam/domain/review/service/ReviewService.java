package com.zhangbo.exam.domain.review.service;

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
import com.zhangbo.exam.common.api.PageResponse;

import java.util.List;

public interface ReviewService {

    ReviewDetailVo detail(Long sheetId);

    PageResponse<ReviewQuestionDetailVo> questionPage(ReviewQuestionQueryDto reviewQuestionQueryDto);

    ReviewReopenResultVo reopen(ReviewReopenDto reviewReopenDto);

    PageResponse<ReviewListItemVo> list(ReviewQueryDto reviewQueryDto);

    PageResponse<ReviewHistoryItemVo> history(ReviewHistoryQueryDto reviewHistoryQueryDto);

    ReviewEffectiveResultVo switchEffective(ReviewEffectiveDto reviewEffectiveDto);

    ReviewScoreResultVo score(ReviewScoreDto reviewScoreDto);
}
