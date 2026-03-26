package com.zhangbo.exam.domain.answer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer_access_log")
public class AnswerAccessLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sheetId;
    private Long sessionId;
    private Long userId;
    private String eventType;
    private String ip;
    private String deviceInfo;
    private String userAgent;
    private String rejectReason;
    private LocalDateTime createdAt;
}
