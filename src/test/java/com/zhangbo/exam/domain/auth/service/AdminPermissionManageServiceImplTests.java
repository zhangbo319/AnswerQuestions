package com.zhangbo.exam.domain.auth.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.AdminMenuQueryDto;
import com.zhangbo.exam.admin.dto.AdminMenuSaveDto;
import com.zhangbo.exam.admin.dto.AdminRoleQueryDto;
import com.zhangbo.exam.admin.dto.AdminRoleSaveDto;
import com.zhangbo.exam.admin.dto.AdminUserQueryDto;
import com.zhangbo.exam.admin.dto.AdminUserSaveDto;
import com.zhangbo.exam.common.api.PageResponse;
import com.zhangbo.exam.domain.auth.entity.SysMenuEntity;
import com.zhangbo.exam.domain.auth.entity.SysRoleEntity;
import com.zhangbo.exam.domain.auth.entity.SysRoleMenuEntity;
import com.zhangbo.exam.domain.auth.entity.SysUserEntity;
import com.zhangbo.exam.domain.auth.entity.SysUserRoleEntity;
import com.zhangbo.exam.domain.auth.mapper.SysMenuMapper;
import com.zhangbo.exam.domain.auth.mapper.SysRoleMapper;
import com.zhangbo.exam.domain.auth.mapper.SysRoleMenuMapper;
import com.zhangbo.exam.domain.auth.mapper.SysUserMapper;
import com.zhangbo.exam.domain.auth.mapper.SysUserRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminPermissionManageServiceImplTests {

    @Mock
    private SysUserMapper sysUserMapper;
    @Mock
    private SysRoleMapper sysRoleMapper;
    @Mock
    private SysMenuMapper sysMenuMapper;
    @Mock
    private SysUserRoleMapper sysUserRoleMapper;
    @Mock
    private SysRoleMenuMapper sysRoleMenuMapper;

    private AdminPermissionManageServiceImpl permissionManageService;

    @BeforeEach
    void setUp() {
        permissionManageService = new AdminPermissionManageServiceImpl(
                sysUserMapper,
                sysRoleMapper,
                sysMenuMapper,
                sysUserRoleMapper,
                sysRoleMenuMapper,
                new BCryptPasswordEncoder()
        );
    }

    @Test
    void shouldMapUserListWithRoleNames() {
        SysUserEntity user = new SysUserEntity();
        user.setId(1L);
        user.setUsername("admin");
        user.setNickname("超级管理员");
        user.setStatus(1);
        user.setSuperAdmin(1);
        Page<SysUserEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(user));

        SysRoleEntity role = new SysRoleEntity();
        role.setId(1L);
        role.setRoleName("超级管理员");

        when(sysUserMapper.selectPage(any(Page.class), any())).thenReturn(page);
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(new SysUserRoleEntity(1L, 1L)));
        when(sysRoleMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(role));

        PageResponse<?> result = permissionManageService.listUsers(new AdminUserQueryDto("admin", 1, 1, 20));

        assertEquals(1, result.getTotal());
        assertEquals("admin", ((com.zhangbo.exam.admin.vo.AdminUserListItemVo) result.getRecords().get(0)).username());
    }

    @Test
    void shouldSaveUserAndReplaceRoles() {
        when(sysUserMapper.selectOne(any())).thenReturn(null);
        when(sysRoleMapper.selectById(11L)).thenReturn(new SysRoleEntity());
        when(sysUserMapper.insert(any(SysUserEntity.class))).thenAnswer(invocation -> {
            SysUserEntity entity = invocation.getArgument(0);
            entity.setId(9L);
            return 1;
        });

        Long userId = permissionManageService.saveUser(new AdminUserSaveDto(null, "lisi", "Pass@123456", "李四", 1, 0, List.of(11L)));

        ArgumentCaptor<SysUserEntity> captor = ArgumentCaptor.forClass(SysUserEntity.class);
        verify(sysUserMapper).insert(captor.capture());
        verify(sysUserRoleMapper).delete(any());
        verify(sysUserRoleMapper).insert(any(SysUserRoleEntity.class));
        assertEquals(9L, userId);
        assertTrue(captor.getValue().getPassword().startsWith("$2"));
    }

    @Test
    void shouldSaveRoleAndReplaceMenus() {
        when(sysRoleMapper.selectOne(any())).thenReturn(null);
        when(sysMenuMapper.selectById(10L)).thenReturn(new SysMenuEntity());
        when(sysRoleMapper.insert(any(SysRoleEntity.class))).thenAnswer(invocation -> {
            SysRoleEntity entity = invocation.getArgument(0);
            entity.setId(8L);
            return 1;
        });

        Long roleId = permissionManageService.saveRole(new AdminRoleSaveDto(null, "阅卷员", "reviewer", 1, List.of(10L)));

        verify(sysRoleMenuMapper).delete(any());
        verify(sysRoleMenuMapper).insert(any(SysRoleMenuEntity.class));
        assertEquals(8L, roleId);
    }

    @Test
    void shouldBuildMenuTree() {
        SysMenuEntity root = new SysMenuEntity();
        root.setId(1L);
        root.setParentId(0L);
        root.setMenuName("系统管理");
        root.setMenuType("directory");
        root.setSortNo(1);
        SysMenuEntity child = new SysMenuEntity();
        child.setId(2L);
        child.setParentId(1L);
        child.setMenuName("用户管理");
        child.setMenuType("menu");
        child.setSortNo(1);

        when(sysMenuMapper.selectList(any())).thenReturn(List.of(root, child));

        List<?> items = permissionManageService.listMenus(new AdminMenuQueryDto(null, 1, null));

        assertEquals(1, items.size());
        assertEquals("系统管理", ((com.zhangbo.exam.admin.vo.AdminMenuListItemVo) items.get(0)).menuName());
    }

    @Test
    void shouldSaveMenu() {
        when(sysMenuMapper.insert(any(SysMenuEntity.class))).thenAnswer(invocation -> {
            SysMenuEntity entity = invocation.getArgument(0);
            entity.setId(6L);
            return 1;
        });

        Long menuId = permissionManageService.saveMenu(new AdminMenuSaveDto(null, 0L, "菜单管理", "menu", "/admin/system/menus",
                "AdminMenuListView", "system:menu:list", "menu", 1, 1, 1));

        assertEquals(6L, menuId);
    }

    @Test
    void shouldMapRoleList() {
        SysRoleEntity role = new SysRoleEntity();
        role.setId(1L);
        role.setRoleName("超级管理员");
        role.setRoleKey("super_admin");
        role.setStatus(1);
        Page<SysRoleEntity> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(role));

        when(sysRoleMapper.selectPage(any(Page.class), any())).thenReturn(page);
        when(sysRoleMenuMapper.selectList(any())).thenReturn(List.of(new SysRoleMenuEntity(1L, 10L)));

        PageResponse<?> result = permissionManageService.listRoles(new AdminRoleQueryDto(null, 1, 1, 20));

        assertEquals(1, result.getTotal());
    }
}
