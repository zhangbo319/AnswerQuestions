package com.zhangbo.exam.domain.question.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhangbo.exam.domain.question.entity.QuestionOptionEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionOptionMapper extends BaseMapper<QuestionOptionEntity> {
}
