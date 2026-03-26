package com.zhangbo.exam.domain.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.CategoryQueryDto;
import com.zhangbo.exam.admin.dto.CategorySaveDto;
import com.zhangbo.exam.admin.vo.CategoryListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.category.entity.DictCategoryEntity;
import com.zhangbo.exam.domain.category.mapper.DictCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final DictCategoryMapper dictCategoryMapper;

    public CategoryServiceImpl(DictCategoryMapper dictCategoryMapper) {
        this.dictCategoryMapper = dictCategoryMapper;
    }

    @Override
    public PageResponse<CategoryListItemVo> list(CategoryQueryDto queryDto) {
        Page<DictCategoryEntity> page = new Page<>(
                queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<DictCategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDto.status() != null, DictCategoryEntity::getStatus, queryDto.status())
                .and(StringUtils.hasText(queryDto.keyword()), w -> w
                        .like(DictCategoryEntity::getCode, queryDto.keyword())
                        .or()
                        .like(DictCategoryEntity::getName, queryDto.keyword()))
                .orderByAsc(DictCategoryEntity::getSortNo)
                .orderByDesc(DictCategoryEntity::getId);

        Page<DictCategoryEntity> resultPage = dictCategoryMapper.selectPage(page, wrapper);
        List<CategoryListItemVo> records = resultPage.getRecords().stream()
                .map(entity -> new CategoryListItemVo(
                        entity.getId(),
                        entity.getCode(),
                        entity.getName(),
                        entity.getSortNo(),
                        entity.getStatus(),
                        entity.getRemark()
                ))
                .toList();

        return new PageResponse<>(resolvePageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public Long save(CategorySaveDto saveDto) {
        DictCategoryEntity entity = new DictCategoryEntity();
        entity.setId(saveDto.id());
        entity.setCode(saveDto.code());
        entity.setName(saveDto.name());
        entity.setSortNo(saveDto.sortNo());
        entity.setStatus(saveDto.status());
        entity.setRemark(saveDto.remark());

        if (saveDto.id() == null) {
            dictCategoryMapper.insert(entity);
            return entity.getId();
        }

        dictCategoryMapper.updateById(entity);
        return entity.getId();
    }

    private long resolvePageTotal(Long pageTotal,
                                  LambdaQueryWrapper<DictCategoryEntity> wrapper,
                                  int recordSize) {
        if (pageTotal != null && pageTotal > 0) {
            return pageTotal;
        }
        Long counted = dictCategoryMapper.selectCount(wrapper);
        if (counted != null && counted > 0) {
            return counted;
        }
        return recordSize;
    }
}
