package com.zhangbo.exam.domain.paper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exam_paper")
public class ExamPaperEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String paperName;
    private String paperMode;
    private Integer durationMinutes;
    private Integer totalScore;
    private Integer passScore;
    private Integer versionNo;
    private String publishStatus;
    private String randomSeed;
    private LocalDateTime publishedAt;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
