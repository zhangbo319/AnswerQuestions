package com.zhangbo.exam.domain.question.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("import_job_error")
public class ImportJobErrorEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long jobId;
    private Integer rowNo;
    private String columnName;
    private String errorMessage;
}
