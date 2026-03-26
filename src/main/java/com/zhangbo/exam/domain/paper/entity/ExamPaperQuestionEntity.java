package com.zhangbo.exam.domain.paper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_paper_question")
public class ExamPaperQuestionEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long paperId;
    private Long ruleId;
    private Long sourceQuestionId;
    private String questionType;
    private String stemSnapshot;
    private String correctAnswerSnapshot;
    private String analysisSnapshot;
    private Integer scoreSnapshot;
    private String categoryNameSnapshot;
    private Integer requiredFlag;
    private Integer defaultSortNo;
}
