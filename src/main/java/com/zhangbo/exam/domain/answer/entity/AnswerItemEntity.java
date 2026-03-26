package com.zhangbo.exam.domain.answer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer_item")
public class AnswerItemEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sheetId;
    private Long paperQuestionId;
    private String questionType;
    private Integer questionSortNo;
    private String userAnswer;
    private Integer autoScore;
    private Integer manualScore;
    private Integer finalScore;
    private Integer correctFlag;
    private LocalDateTime answeredAt;
}
