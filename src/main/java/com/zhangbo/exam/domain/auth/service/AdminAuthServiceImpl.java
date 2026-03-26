package com.zhangbo.exam.domain.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhangbo.exam.admin.dto.AdminLoginDto;
import com.zhangbo.exam.admin.vo.AdminCurrentUserVo;
import com.zhangbo.exam.admin.vo.AdminLoginVo;
import com.zhangbo.exam.admin.vo.AdminMenuTreeVo;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminAuthServiceImpl implements AdminAuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final AdminJwtTokenService adminJwtTokenService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminAuthServiceImpl(SysUserMapper sysUserMapper,
                                SysRoleMapper sysRoleMapper,
                                SysMenuMapper sysMenuMapper,
                                SysUserRoleMapper sysUserRoleMapper,
                                SysRoleMenuMapper sysRoleMenuMapper,
                                AdminJwtTokenService adminJwtTokenService,
                                BCryptPasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysMenuMapper = sysMenuMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.adminJwtTokenService = adminJwtTokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AdminLoginVo login(AdminLoginDto loginDto) {
        if (loginDto == null || !StringUtils.hasText(loginDto.username()) || !StringUtils.hasText(loginDto.password())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        SysUserEntity user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getUsername, loginDto.username()));
        if (user == null || !passwordEncoder.matches(loginDto.password(), user.getPassword())) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_LOGIN_FAILED);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_USER_DISABLED);
        }
        boolean superAdmin = user.getSuperAdmin() != null && user.getSuperAdmin() == 1;
        String token = adminJwtTokenService.generateToken(user.getId(), user.getUsername(), superAdmin);

        SysUserEntity update = new SysUserEntity();
        update.setId(user.getId());
        update.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(update);

        return new AdminLoginVo(token, "Bearer", adminJwtTokenService.getExpireSeconds(), buildCurrentUser(user));
    }

    @Override
    public AdminCurrentUserVo currentUser(Long userId) {
        SysUserEntity user = requireUser(userId);
        return buildCurrentUser(user);
    }

    private AdminCurrentUserVo buildCurrentUser(SysUserEntity user) {
        boolean superAdmin = user.getSuperAdmin() != null && user.getSuperAdmin() == 1;
        List<SysRoleEntity> roles = loadUserRoles(user.getId());
        List<SysMenuEntity> menus = superAdmin ? loadAllActiveMenus() : loadMenusByUserRoles(user.getId());
        List<String> roleKeys = roles.stream()
                .filter(role -> role.getStatus() != null && role.getStatus() == 1)
                .map(SysRoleEntity::getRoleKey)
                .distinct()
                .toList();
        List<String> permKeys = superAdmin
                ? List.of("*:*:*")
                : menus.stream()
                .map(SysMenuEntity::getPermKey)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        return new AdminCurrentUserVo(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                superAdmin,
                roleKeys,
                permKeys
        );
    }

    @Override
    public List<AdminMenuTreeVo> menuTree(Long userId) {
        SysUserEntity user = requireUser(userId);
        boolean superAdmin = user.getSuperAdmin() != null && user.getSuperAdmin() == 1;
        List<SysMenuEntity> menus = superAdmin ? loadAllActiveMenus() : loadMenusByUserRoles(userId);
        List<SysMenuEntity> routeMenus = menus.stream()
                .filter(menu -> menu.getVisible() == null || menu.getVisible() == 1)
                .filter(menu -> menu.getStatus() == null || menu.getStatus() == 1)
                .filter(menu -> !"button".equals(menu.getMenuType()))
                .sorted(Comparator.comparing(SysMenuEntity::getSortNo, Comparator.nullsLast(Integer::compareTo)))
                .toList();
        Map<Long, List<SysMenuEntity>> childrenMap = routeMenus.stream()
                .collect(Collectors.groupingBy(menu -> menu.getParentId() == null ? 0L : menu.getParentId()));
        return buildMenuTree(childrenMap, 0L);
    }

    private List<AdminMenuTreeVo> buildMenuTree(Map<Long, List<SysMenuEntity>> childrenMap, Long parentId) {
        return childrenMap.getOrDefault(parentId, List.of()).stream()
                .sorted(Comparator.comparing(SysMenuEntity::getSortNo, Comparator.nullsLast(Integer::compareTo)))
                .map(menu -> new AdminMenuTreeVo(
                        menu.getId(),
                        menu.getParentId(),
                        menu.getMenuName(),
                        menu.getMenuType(),
                        menu.getRoutePath(),
                        menu.getComponentPath(),
                        menu.getPermKey(),
                        menu.getIcon(),
                        menu.getSortNo(),
                        buildMenuTree(childrenMap, menu.getId())
                ))
                .toList();
    }

    private SysUserEntity requireUser(Long userId) {
        if (userId == null) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_UNAUTHORIZED);
        }
        SysUserEntity user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_UNAUTHORIZED);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_USER_DISABLED);
        }
        return user;
    }

    private List<SysRoleEntity> loadUserRoles(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleEntity>()
                        .eq(SysUserRoleEntity::getUserId, userId))
                .stream()
                .map(SysUserRoleEntity::getRoleId)
                .distinct()
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return sysRoleMapper.selectBatchIds(roleIds).stream()
                .filter(role -> role.getStatus() == null || role.getStatus() == 1)
                .toList();
    }

    private List<SysMenuEntity> loadMenusByUserRoles(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleEntity>()
                        .eq(SysUserRoleEntity::getUserId, userId))
                .stream()
                .map(SysUserRoleEntity::getRoleId)
                .distinct()
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> menuIds = new ArrayList<>(new LinkedHashSet<>(sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuEntity>()
                        .in(SysRoleMenuEntity::getRoleId, roleIds))
                .stream()
                .map(SysRoleMenuEntity::getMenuId)
                .toList()));
        if (menuIds.isEmpty()) {
            return List.of();
        }
        return sysMenuMapper.selectBatchIds(menuIds).stream()
                .filter(menu -> menu.getStatus() == null || menu.getStatus() == 1)
                .toList();
    }

    private List<SysMenuEntity> loadAllActiveMenus() {
        return sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenuEntity>()
                .eq(SysMenuEntity::getStatus, 1)
                .eq(SysMenuEntity::getVisible, 1)
                .orderByAsc(SysMenuEntity::getSortNo));
    }
}
