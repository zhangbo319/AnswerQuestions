package com.zhangbo.exam.domain.review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("subjective_score_record")
public class SubjectiveScoreRecordEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long answerItemId;
    private Long reviewerId;
    private Integer score;
    private String commentText;
    private Integer reviewRound;
    private Integer effectiveFlag;
    private LocalDateTime scoredAt;
}
