package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminRoleController;
import com.zhangbo.exam.admin.dto.AdminRoleSaveDto;
import com.zhangbo.exam.admin.vo.AdminMenuOptionVo;
import com.zhangbo.exam.admin.vo.AdminRoleDetailVo;
import com.zhangbo.exam.admin.vo.AdminRoleListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.service.AdminPermissionGuard;
import com.zhangbo.exam.domain.auth.service.AdminPermissionManageService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminRoleController.class)
class AdminRoleControllerTests {

    private static final String AUTHORIZATION = "Bearer admin-token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdminPermissionManageService permissionManageService;

    @MockBean
    private AdminPermissionGuard adminPermissionGuard;

    @Test
    void shouldReturnRoleList() throws Exception {
        when(permissionManageService.listRoles(any())).thenReturn(new PageResponse<>(1, List.of(
                new AdminRoleListItemVo(1L, "超级管理员", "super_admin", 1, 12)
        )));
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:role:list");

        mockMvc.perform(post("/admin/system/role/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].roleKey").value("super_admin"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:role:list");
    }

    @Test
    void shouldReturnRoleDetail() throws Exception {
        when(permissionManageService.roleDetail(2L)).thenReturn(
                new AdminRoleDetailVo(2L, "阅卷员", "reviewer", 1, List.of(10L),
                        List.of(new AdminMenuOptionVo(10L, 0L, "评分管理", "menu")))
        );
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:role:list");

        mockMvc.perform(get("/admin/system/role/2")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roleName").value("阅卷员"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:role:list");
    }

    @Test
    void shouldSaveRole() throws Exception {
        when(permissionManageService.saveRole(any(AdminRoleSaveDto.class))).thenReturn(5L);
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:role:edit");

        mockMvc.perform(post("/admin/system/role/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminRoleSaveDto(null, "运维管理员", "ops_admin", 1, List.of(1L, 2L))
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(5L));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:role:edit");
    }
}
