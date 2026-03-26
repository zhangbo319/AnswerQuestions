package com.zhangbo.exam.domain.session.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exam_session")
public class ExamSessionEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long paperId;
    private String sessionName;
    private String sessionCode;
    private String bgType;
    private String bgValue;
    private Integer enableH5Entry;
    private Integer enableSseTrialMode;
    private String status;
    private Integer manualClosedFlag;
    private LocalDateTime publishTime;
    private LocalDateTime closeTime;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
