package com.zhangbo.exam.domain.paper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_paper_question_option")
public class ExamPaperQuestionOptionEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long paperQuestionId;
    private String optionKey;
    private String optionText;
    private Integer sortNo;
}
