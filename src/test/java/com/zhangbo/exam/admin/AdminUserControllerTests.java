package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminUserController;
import com.zhangbo.exam.admin.dto.AdminUserSaveDto;
import com.zhangbo.exam.admin.vo.AdminRoleOptionVo;
import com.zhangbo.exam.admin.vo.AdminUserDetailVo;
import com.zhangbo.exam.admin.vo.AdminUserListItemVo;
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

@WebMvcTest(AdminUserController.class)
class AdminUserControllerTests {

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
    void shouldReturnUserList() throws Exception {
        when(permissionManageService.listUsers(any())).thenReturn(new PageResponse<>(1, List.of(
                new AdminUserListItemVo(1L, "admin", "超级管理员", 1, 1, List.of("超级管理员"))
        )));
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:user:list");

        mockMvc.perform(post("/admin/system/user/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].username").value("admin"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:user:list");
    }

    @Test
    void shouldReturnUserDetail() throws Exception {
        when(permissionManageService.userDetail(2L)).thenReturn(
                new AdminUserDetailVo(2L, "zhangsan", "张三", 1, 0, List.of(11L),
                        List.of(new AdminRoleOptionVo(11L, "阅卷员", "reviewer")))
        );
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:user:list");

        mockMvc.perform(get("/admin/system/user/2")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("张三"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:user:list");
    }

    @Test
    void shouldSaveUser() throws Exception {
        when(permissionManageService.saveUser(any(AdminUserSaveDto.class))).thenReturn(7L);
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:user:edit");

        mockMvc.perform(post("/admin/system/user/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminUserSaveDto(null, "lisi", "Pass@123456", "李四", 1, 0, List.of(11L))
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(7L));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:user:edit");
    }
}
