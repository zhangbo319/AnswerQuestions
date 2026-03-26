package com.zhangbo.exam.domain.auth.service;

import com.zhangbo.exam.admin.dto.AdminLoginDto;
import com.zhangbo.exam.admin.vo.AdminCurrentUserVo;
import com.zhangbo.exam.admin.vo.AdminLoginVo;
import com.zhangbo.exam.admin.vo.AdminMenuTreeVo;
import com.zhangbo.exam.common.exception.BizException;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAuthServiceImplTests {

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

    @Mock
    private AdminJwtTokenService adminJwtTokenService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void shouldLoginAndUpdateLastLoginTime() {
        AdminAuthServiceImpl service = new AdminAuthServiceImpl(
                sysUserMapper,
                sysRoleMapper,
                sysMenuMapper,
                sysUserRoleMapper,
                sysRoleMenuMapper,
                adminJwtTokenService,
                passwordEncoder
        );

        SysUserEntity user = new SysUserEntity();
        user.setId(1L);
        user.setUsername("admin");
        user.setNickname("超级管理员");
        user.setStatus(1);
        user.setSuperAdmin(1);
        user.setPassword(passwordEncoder.encode("Admin@123456"));

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(adminJwtTokenService.generateToken(1L, "admin", true)).thenReturn("token-001");

        AdminLoginVo result = service.login(new AdminLoginDto("admin", "Admin@123456"));

        assertEquals("token-001", result.accessToken());
        assertEquals("admin", result.userInfo().username());
        assertTrue(result.userInfo().superAdmin());

        ArgumentCaptor<SysUserEntity> captor = ArgumentCaptor.forClass(SysUserEntity.class);
        verify(sysUserMapper).updateById(captor.capture());
        assertEquals(1L, captor.getValue().getId());
        assertTrue(captor.getValue().getLastLoginTime() != null);
    }

    @Test
    void shouldRejectWhenPasswordInvalid() {
        AdminAuthServiceImpl service = new AdminAuthServiceImpl(
                sysUserMapper,
                sysRoleMapper,
                sysMenuMapper,
                sysUserRoleMapper,
                sysRoleMenuMapper,
                adminJwtTokenService,
                passwordEncoder
        );

        SysUserEntity user = new SysUserEntity();
        user.setId(1L);
        user.setUsername("admin");
        user.setNickname("超级管理员");
        user.setStatus(1);
        user.setSuperAdmin(0);
        user.setPassword(passwordEncoder.encode("Admin@123456"));

        when(sysUserMapper.selectOne(any())).thenReturn(user);

        assertThrows(BizException.class, () -> service.login(new AdminLoginDto("admin", "wrong-password")));
    }

    @Test
    void shouldBuildCurrentUserWithRolesAndPerms() {
        AdminAuthServiceImpl service = new AdminAuthServiceImpl(
                sysUserMapper,
                sysRoleMapper,
                sysMenuMapper,
                sysUserRoleMapper,
                sysRoleMenuMapper,
                adminJwtTokenService,
                passwordEncoder
        );

        SysUserEntity user = new SysUserEntity();
        user.setId(2L);
        user.setUsername("editor");
        user.setNickname("运营编辑");
        user.setStatus(1);
        user.setSuperAdmin(0);

        SysRoleEntity role = new SysRoleEntity();
        role.setId(11L);
        role.setRoleKey("operator");
        role.setRoleName("运营角色");
        role.setStatus(1);

        SysMenuEntity menu = new SysMenuEntity();
        menu.setId(101L);
        menu.setMenuType("button");
        menu.setPermKey("paper:publish");
        menu.setStatus(1);

        when(sysUserMapper.selectById(2L)).thenReturn(user);
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(new SysUserRoleEntity(2L, 11L)));
        when(sysRoleMapper.selectBatchIds(List.of(11L))).thenReturn(List.of(role));
        when(sysRoleMenuMapper.selectList(any())).thenReturn(List.of(new SysRoleMenuEntity(11L, 101L)));
        when(sysMenuMapper.selectBatchIds(List.of(101L))).thenReturn(List.of(menu));

        AdminCurrentUserVo result = service.currentUser(2L);

        assertEquals("editor", result.username());
        assertEquals("operator", result.roleKeys().get(0));
        assertEquals("paper:publish", result.permKeys().get(0));
        assertFalse(result.superAdmin());
    }

    @Test
    void shouldBuildMenuTreeWithoutButtonNodes() {
        AdminAuthServiceImpl service = new AdminAuthServiceImpl(
                sysUserMapper,
                sysRoleMapper,
                sysMenuMapper,
                sysUserRoleMapper,
                sysRoleMenuMapper,
                adminJwtTokenService,
                passwordEncoder
        );

        SysUserEntity user = new SysUserEntity();
        user.setId(2L);
        user.setUsername("editor");
        user.setNickname("运营编辑");
        user.setStatus(1);
        user.setSuperAdmin(0);

        SysMenuEntity directory = new SysMenuEntity();
        directory.setId(10L);
        directory.setParentId(0L);
        directory.setMenuName("系统管理");
        directory.setMenuType("directory");
        directory.setRoutePath("/admin/system");
        directory.setSortNo(1);
        directory.setVisible(1);
        directory.setStatus(1);

        SysMenuEntity menu = new SysMenuEntity();
        menu.setId(11L);
        menu.setParentId(10L);
        menu.setMenuName("用户管理");
        menu.setMenuType("menu");
        menu.setRoutePath("/admin/system/users");
        menu.setComponentPath("AdminUserListView");
        menu.setSortNo(1);
        menu.setVisible(1);
        menu.setStatus(1);

        SysMenuEntity button = new SysMenuEntity();
        button.setId(12L);
        button.setParentId(11L);
        button.setMenuName("用户新增");
        button.setMenuType("button");
        button.setPermKey("system:user:add");
        button.setSortNo(1);
        button.setVisible(1);
        button.setStatus(1);

        when(sysUserMapper.selectById(2L)).thenReturn(user);
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(new SysUserRoleEntity(2L, 11L)));
        when(sysRoleMenuMapper.selectList(any())).thenReturn(List.of(
                new SysRoleMenuEntity(11L, 10L),
                new SysRoleMenuEntity(11L, 11L),
                new SysRoleMenuEntity(11L, 12L)
        ));
        when(sysMenuMapper.selectBatchIds(List.of(10L, 11L, 12L))).thenReturn(List.of(directory, menu, button));

        List<AdminMenuTreeVo> result = service.menuTree(2L);

        assertEquals(1, result.size());
        assertEquals("系统管理", result.get(0).menuName());
        assertEquals(1, result.get(0).children().size());
        assertEquals("用户管理", result.get(0).children().get(0).menuName());
        assertTrue(result.get(0).children().get(0).children().isEmpty());
    }
}
