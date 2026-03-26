package com.zhangbo.exam.domain.session.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("session_receiver_send_log")
public class SessionReceiverSendLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private Long receiverId;
    private Long userId;
    private String operationType;
    private Integer successFlag;
    private Integer errorCode;
    private String rawErrorCode;
    private String errorMessage;
    private String cardMessageId;
    private String batchNo;
    private String contentJson;
    private LocalDateTime createdAt;
}
