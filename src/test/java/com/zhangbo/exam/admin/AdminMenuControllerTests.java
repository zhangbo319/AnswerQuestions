package com.zhangbo.exam.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.admin.controller.AdminMenuController;
import com.zhangbo.exam.admin.dto.AdminMenuSaveDto;
import com.zhangbo.exam.admin.vo.AdminMenuDetailVo;
import com.zhangbo.exam.admin.vo.AdminMenuListItemVo;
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

@WebMvcTest(AdminMenuController.class)
class AdminMenuControllerTests {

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
    void shouldReturnMenuList() throws Exception {
        when(permissionManageService.listMenus(any())).thenReturn(List.of(
                new AdminMenuListItemVo(1L, 0L, "系统管理", "directory", "/admin/system", null, null, "settings", 1, 1, 1, List.of())
        ));
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:menu:list");

        mockMvc.perform(post("/admin/system/menu/list")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].menuName").value("系统管理"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:menu:list");
    }

    @Test
    void shouldReturnMenuDetail() throws Exception {
        when(permissionManageService.menuDetail(1L)).thenReturn(
                new AdminMenuDetailVo(1L, 0L, "用户管理", "menu", "/admin/system/users", "AdminUserListView",
                        "system:user:list", "users", 1, 1, 1)
        );
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:menu:list");

        mockMvc.perform(get("/admin/system/menu/1")
                        .header("Authorization", AUTHORIZATION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.menuName").value("用户管理"));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:menu:list");
    }

    @Test
    void shouldSaveMenu() throws Exception {
        when(permissionManageService.saveMenu(any(AdminMenuSaveDto.class))).thenReturn(9L);
        doNothing().when(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:menu:edit");

        mockMvc.perform(post("/admin/system/menu/save")
                        .header("Authorization", AUTHORIZATION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminMenuSaveDto(null, 0L, "菜单管理", "menu", "/admin/system/menus",
                                        "AdminMenuListView", "system:menu:list", "menu", 1, 1, 3)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(9L));

        verify(adminPermissionGuard).requirePerm(AUTHORIZATION, "system:menu:edit");
    }
}
