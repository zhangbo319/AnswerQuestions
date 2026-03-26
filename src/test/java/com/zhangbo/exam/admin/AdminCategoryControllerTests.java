package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminCategoryController;
import com.zhangbo.exam.admin.dto.CategoryQueryDto;
import com.zhangbo.exam.admin.dto.CategorySaveDto;
import com.zhangbo.exam.admin.vo.CategoryListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.category.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminCategoryController.class)
class AdminCategoryControllerTests {

    private static final String AUTHORIZATION = "Bearer admin-token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnPagedCategoryList() throws Exception {
        PageResponse<CategoryListItemVo> pageResponse = new PageResponse<>(
                1,
                List.of(new CategoryListItemVo(1L, "security", "安全合规", 1, 1, "考试分类"))
        );
        when(categoryService.list(any(CategoryQueryDto.class))).thenReturn(pageResponse);

        mockMvc.perform(post("/admin/category/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryQueryDto("安全", 1, 1, 20))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].code").value("security"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "category:list");
    }

    @Test
    void shouldReturnSavedCategoryId() throws Exception {
        when(categoryService.save(any(CategorySaveDto.class))).thenReturn(1L);
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "category:edit");

        mockMvc.perform(post("/admin/category/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategorySaveDto(1L, "security", "安全合规", 1, 1, "考试分类"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(1));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "category:edit");
    }
}
