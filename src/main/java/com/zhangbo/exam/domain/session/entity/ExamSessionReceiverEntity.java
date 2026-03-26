package com.zhangbo.exam.domain.session.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exam_session_receiver")
public class ExamSessionReceiverEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private Long userId;
    private String receiveStatus;
    private String cardMessageId;
    private LocalDateTime receiveTime;
    private String sendErrorMessage;
    private Integer sendErrorCode;
    private String answerStatus;
    private LocalDateTime lastEnterTime;
}
