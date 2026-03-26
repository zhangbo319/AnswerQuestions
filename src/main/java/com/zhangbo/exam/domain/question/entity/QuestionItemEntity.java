package com.zhangbo.exam.domain.question.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("question_item")
public class QuestionItemEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bankId;
    private String questionType;
    private String stem;
    private String correctAnswer;
    private String analysis;
    private Integer score;
    private Long categoryId;
    private Integer requiredFlag;
    private Integer sortNo;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
