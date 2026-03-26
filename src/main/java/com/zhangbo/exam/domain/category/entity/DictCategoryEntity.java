package com.zhangbo.exam.domain.category.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dict_category")
public class DictCategoryEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;
    private String name;
    private Integer sortNo;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
