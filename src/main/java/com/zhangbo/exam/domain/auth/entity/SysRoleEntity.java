package com.zhangbo.exam.domain.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_role")
public class SysRoleEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String roleName;
    private String roleKey;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
