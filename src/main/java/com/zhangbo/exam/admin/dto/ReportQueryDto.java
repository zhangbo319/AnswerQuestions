package com.zhangbo.exam.admin.dto;

import lombok.Data;

@Data
public class ReportQueryDto {

    private String departmentId;
    private String entryType;
    private String startTime;
    private String endTime;
    private Integer pageNo;
    private Integer pageSize;
}
