package com.zhangbo.exam.domain.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("feishu_user")
public class FeishuUserEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String openId;
    private String userId;
    private String unionId;
    private String tenantKey;
    private String name;
    private String employeeNo;
    private String primaryDepartmentId;
    private String primaryDepartmentName;
    private String departmentPathSnapshot;
    private String mobile;
    private String email;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
