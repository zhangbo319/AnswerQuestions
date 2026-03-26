package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminAuthController;
import com.zhangbo.exam.admin.dto.AdminLoginDto;
import com.zhangbo.exam.admin.vo.AdminCurrentUserVo;
import com.zhangbo.exam.admin.vo.AdminLoginVo;
import com.zhangbo.exam.admin.vo.AdminMenuTreeVo;
import com.zhangbo.exam.domain.auth.service.AdminAuthService;
import com.zhangbo.exam.domain.auth.service.AdminJwtTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminAuthController.class)
class AdminAuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AdminAuthService adminAuthService;

    @MockBean
    private AdminJwtTokenService adminJwtTokenService;

    @Test
    void shouldLoginSuccessfully() throws Exception {
        when(adminAuthService.login(any(AdminLoginDto.class))).thenReturn(
                new AdminLoginVo(
                        "token-001",
                        "Bearer",
                        7200L,
                        new AdminCurrentUserVo(
                                1L,
                                "admin",
                                "超级管理员",
                                true,
                                List.of("super_admin"),
                                List.of("*:*:*")
                        )
                )
        );

        mockMvc.perform(post("/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminLoginDto("admin", "Admin@123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accessToken").value("token-001"))
                .andExpect(jsonPath("$.data.userInfo.username").value("admin"));
    }

    @Test
    void shouldReturnCurrentUser() throws Exception {
        when(adminJwtTokenService.parseUserId("token-001")).thenReturn(1L);
        when(adminAuthService.currentUser(1L)).thenReturn(
                new AdminCurrentUserVo(
                        1L,
                        "admin",
                        "超级管理员",
                        true,
                        List.of("super_admin"),
                        List.of("session:list", "paper:publish")
                )
        );

        mockMvc.perform(get("/admin/auth/me")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.permKeys[1]").value("paper:publish"));
    }

    @Test
    void shouldReturnMenuTree() throws Exception {
        when(adminJwtTokenService.parseUserId("token-001")).thenReturn(1L);
        when(adminAuthService.menuTree(1L)).thenReturn(List.of(
                new AdminMenuTreeVo(
                        10L,
                        0L,
                        "系统管理",
                        "directory",
                        "/admin/system",
                        "",
                        "",
                        "settings",
                        1,
                        List.of(
                                new AdminMenuTreeVo(
                                        11L,
                                        10L,
                                        "用户管理",
                                        "menu",
                                        "/admin/system/users",
                                        "AdminUserListView",
                                        "system:user:list",
                                        "users",
                                        1,
                                        List.of()
                                )
                        )
                )
        ));

        mockMvc.perform(get("/admin/auth/menus")
                        .header("Authorization", "Bearer token-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].menuName").value("系统管理"))
                .andExpect(jsonPath("$.data[0].children[0].menuName").value("用户管理"));
    }
}
