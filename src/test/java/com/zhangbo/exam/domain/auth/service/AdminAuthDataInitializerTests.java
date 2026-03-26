package com.zhangbo.exam.domain.auth.service;

import com.zhangbo.exam.common.config.AdminAuthProperties;
import com.zhangbo.exam.domain.auth.entity.SysMenuEntity;
import com.zhangbo.exam.domain.auth.entity.SysRoleEntity;
import com.zhangbo.exam.domain.auth.entity.SysUserEntity;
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

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAuthDataInitializerTests {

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

    @Test
    void shouldInitializeButtonMenusForCoreAdminActions() throws Exception {
        AdminAuthProperties properties = new AdminAuthProperties();
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        AdminAuthDataInitializer initializer = new AdminAuthDataInitializer(
                sysUserMapper,
                sysRoleMapper,
                sysMenuMapper,
                sysUserRoleMapper,
                sysRoleMenuMapper,
                properties,
                passwordEncoder
        );

        AtomicLong roleIdGenerator = new AtomicLong(1L);
        AtomicLong userIdGenerator = new AtomicLong(10L);
        AtomicLong menuIdGenerator = new AtomicLong(100L);

        when(sysRoleMapper.selectOne(any())).thenReturn(null);
        when(sysRoleMapper.insert(any(SysRoleEntity.class))).thenAnswer(invocation -> {
            SysRoleEntity role = invocation.getArgument(0);
            role.setId(roleIdGenerator.getAndIncrement());
            return 1;
        });
        when(sysUserMapper.selectOne(any())).thenReturn(null);
        when(sysUserMapper.insert(any(SysUserEntity.class))).thenAnswer(invocation -> {
            SysUserEntity user = invocation.getArgument(0);
            user.setId(userIdGenerator.getAndIncrement());
            return 1;
        });
        when(sysUserRoleMapper.selectCount(any())).thenReturn(0L);
        when(sysRoleMenuMapper.selectCount(any())).thenReturn(0L);
        when(sysMenuMapper.selectOne(any())).thenReturn(null);
        when(sysMenuMapper.insert(any(SysMenuEntity.class))).thenAnswer(invocation -> {
            SysMenuEntity menu = invocation.getArgument(0);
            menu.setId(menuIdGenerator.getAndIncrement());
            return 1;
        });

        initializer.run(null);

        ArgumentCaptor<SysMenuEntity> captor = ArgumentCaptor.forClass(SysMenuEntity.class);
        verify(sysMenuMapper, times(33)).insert(captor.capture());

        List<String> permKeys = captor.getAllValues().stream()
                .map(SysMenuEntity::getPermKey)
                .toList();

        assertTrue(permKeys.contains("task:center:retry"));
        assertTrue(permKeys.contains("session:edit"));
        assertTrue(permKeys.contains("session:publish"));
        assertTrue(permKeys.contains("session:close"));
        assertTrue(permKeys.contains("session:import"));
        assertTrue(permKeys.contains("session:send"));
        assertTrue(permKeys.contains("paper:edit"));
        assertTrue(permKeys.contains("paper:publish"));
        assertTrue(permKeys.contains("paper:copy"));
        assertTrue(permKeys.contains("questionbank:edit"));
        assertTrue(permKeys.contains("questionbank:import"));
        assertTrue(permKeys.contains("questionbank:question:save"));
        assertTrue(permKeys.contains("category:edit"));
        assertTrue(permKeys.contains("system:user:edit"));
        assertTrue(permKeys.contains("system:role:edit"));
        assertTrue(permKeys.contains("system:menu:edit"));
        assertTrue(permKeys.contains("operationlog:list"));
        assertTrue(permKeys.contains("report:refresh"));
        assertTrue(permKeys.contains("review:score"));
        assertTrue(permKeys.contains("review:history"));
        assertTrue(permKeys.contains("review:reopen"));
    }
}
