package com.zhangbo.exam.domain.category.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.CategoryQueryDto;
import com.zhangbo.exam.admin.dto.CategorySaveDto;
import com.zhangbo.exam.admin.vo.CategoryListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.category.entity.DictCategoryEntity;
import com.zhangbo.exam.domain.category.mapper.DictCategoryMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTests {

    @Mock
    private DictCategoryMapper dictCategoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void shouldMapPagedCategoryResult() {
        DictCategoryEntity entity = new DictCategoryEntity();
        entity.setId(1L);
        entity.setCode("security");
        entity.setName("安全合规");
        entity.setSortNo(1);
        entity.setStatus(1);
        entity.setRemark("考试分类");

        Page<DictCategoryEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(java.util.List.of(entity));

        when(dictCategoryMapper.selectPage(any(Page.class), any())).thenReturn(page);

        PageResponse<CategoryListItemVo> response = categoryService.list(new CategoryQueryDto("安全", 1, 1, 20));

        assertEquals(1, response.getTotal());
        assertEquals(1, response.getRecords().size());
        assertEquals("security", response.getRecords().get(0).code());
        assertEquals("安全合规", response.getRecords().get(0).name());
    }

    @Test
    void shouldInsertCategoryWhenIdIsNull() {
        when(dictCategoryMapper.insert(any(DictCategoryEntity.class))).thenAnswer(invocation -> {
            DictCategoryEntity entity = invocation.getArgument(0);
            entity.setId(100L);
            return 1;
        });

        Long id = categoryService.save(new CategorySaveDto(null, "security", "安全合规", 1, 1, "考试分类"));

        ArgumentCaptor<DictCategoryEntity> captor = ArgumentCaptor.forClass(DictCategoryEntity.class);
        verify(dictCategoryMapper).insert(captor.capture());
        assertEquals(100L, id);
        assertEquals("security", captor.getValue().getCode());
        assertEquals("安全合规", captor.getValue().getName());
    }

    @Test
    void shouldUpdateCategoryWhenIdExists() {
        when(dictCategoryMapper.updateById(any(DictCategoryEntity.class))).thenReturn(1);

        Long id = categoryService.save(new CategorySaveDto(8L, "product", "产品知识", 2, 1, "更新"));

        ArgumentCaptor<DictCategoryEntity> captor = ArgumentCaptor.forClass(DictCategoryEntity.class);
        verify(dictCategoryMapper).updateById(captor.capture());
        assertEquals(8L, id);
        assertNotNull(captor.getValue());
        assertEquals(8L, captor.getValue().getId());
        assertEquals("product", captor.getValue().getCode());
        assertEquals("产品知识", captor.getValue().getName());
    }
}
