package com.zhangbo.exam.domain.paper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_paper_rule")
public class ExamPaperRuleEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long paperId;
    private Long sourceBankId;
    private String questionType;
    private Integer questionCount;
    private Integer expectedScore;
    private Integer sortNo;
}
