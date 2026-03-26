package com.zhangbo.exam.domain.session.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExamSessionMapper extends BaseMapper<ExamSessionEntity> {
}
