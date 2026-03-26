package com.zhangbo.exam.domain.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("report_export_job")
public class ReportExportJobEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private String exportType;
    private String filterJson;
    private String fileUrl;
    private String jobStatus;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;
}
