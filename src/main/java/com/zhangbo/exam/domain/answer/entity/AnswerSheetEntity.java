package com.zhangbo.exam.domain.answer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer_sheet")
public class AnswerSheetEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private Long paperId;
    private Long receiverId;
    private Long userId;
    private String entryType;
    private String h5Name;
    private String h5Mobile;
    private Integer interactiveMode;
    private Integer currentQuestionIndex;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private LocalDateTime deadlineTime;
    private String submitType;
    private String sheetStatus;
    private Integer objectiveScore;
    private Integer subjectiveScore;
    private Integer finalScore;
    private Integer passFlag;
    private Integer currentVersion;
    private String questionOrderSnapshot;
    private String optionOrderSnapshot;
}
