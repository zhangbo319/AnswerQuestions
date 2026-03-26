package com.zhangbo.exam.domain.category.service;

import com.zhangbo.exam.admin.dto.CategoryQueryDto;
import com.zhangbo.exam.admin.dto.CategorySaveDto;
import com.zhangbo.exam.admin.vo.CategoryListItemVo;
import com.zhangbo.exam.common.api.PageResponse;

public interface CategoryService {

    PageResponse<CategoryListItemVo> list(CategoryQueryDto queryDto);

    Long save(CategorySaveDto saveDto);
}
