package com.zhangbo.exam.domain.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exam_operation_log")
public class ReportExportJobLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private Long paperId;
    private Long operatorId;
    private String operationType;
    private String targetType;
    private Long targetId;
    private Integer successFlag;
    private Integer errorCode;
    private String errorMessage;
    private String cardMessageId;
    private String contentJson;
    private LocalDateTime createdAt;
}
