package com.zhangbo.exam.domain.question.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("import_job")
public class ImportJobEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileName;
    private String fileType;
    private String bankName;
    private String bankType;
    private byte[] fileContent;
    private Long retryFromJobId;
    private Integer retryCount;
    private String jobStatus;
    private Integer totalRows;
    private Integer successRows;
    private Integer failedRows;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private Long createdBy;
}
