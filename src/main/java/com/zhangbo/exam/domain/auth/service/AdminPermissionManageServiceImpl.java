package com.zhangbo.exam.domain.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhangbo.exam.admin.dto.AdminMenuQueryDto;
import com.zhangbo.exam.admin.dto.AdminMenuSaveDto;
import com.zhangbo.exam.admin.dto.AdminRoleQueryDto;
import com.zhangbo.exam.admin.dto.AdminRoleSaveDto;
import com.zhangbo.exam.admin.dto.AdminUserQueryDto;
import com.zhangbo.exam.admin.dto.AdminUserSaveDto;
import com.zhangbo.exam.admin.vo.AdminMenuDetailVo;
import com.zhangbo.exam.admin.vo.AdminMenuListItemVo;
import com.zhangbo.exam.admin.vo.AdminMenuOptionVo;
import com.zhangbo.exam.admin.vo.AdminRoleDetailVo;
import com.zhangbo.exam.admin.vo.AdminRoleListItemVo;
import com.zhangbo.exam.admin.vo.AdminRoleOptionVo;
import com.zhangbo.exam.admin.vo.AdminUserDetailVo;
import com.zhangbo.exam.admin.vo.AdminUserListItemVo;
import com.zhangbo.exam.common.api.PageResponse;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminPermissionManageServiceImpl implements AdminPermissionManageService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminPermissionManageServiceImpl(SysUserMapper sysUserMapper,
                                            SysRoleMapper sysRoleMapper,
                                            SysMenuMapper sysMenuMapper,
                                            SysUserRoleMapper sysUserRoleMapper,
                                            SysRoleMenuMapper sysRoleMenuMapper,
                                            BCryptPasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysMenuMapper = sysMenuMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResponse<AdminUserListItemVo> listUsers(AdminUserQueryDto queryDto) {
        Page<SysUserEntity> page = new Page<>(
                queryDto == null || queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto == null || queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<SysUserEntity> wrapper = new LambdaQueryWrapper<SysUserEntity>()
                .eq(queryDto != null && queryDto.status() != null, SysUserEntity::getStatus, queryDto.status())
                .and(queryDto != null && StringUtils.hasText(queryDto.keyword()), q -> q
                        .like(SysUserEntity::getUsername, queryDto.keyword())
                        .or()
                        .like(SysUserEntity::getNickname, queryDto.keyword()))
                .orderByDesc(SysUserEntity::getId);
        Page<SysUserEntity> resultPage = sysUserMapper.selectPage(page, wrapper);
        List<Long> userIds = resultPage.getRecords().stream().map(SysUserEntity::getId).toList();
        Map<Long, List<String>> roleNamesByUserId = loadRoleNamesByUserIds(userIds);
        List<AdminUserListItemVo> records = resultPage.getRecords().stream()
                .map(user -> new AdminUserListItemVo(
                        user.getId(),
                        user.getUsername(),
                        user.getNickname(),
                        user.getStatus(),
                        user.getSuperAdmin(),
                        roleNamesByUserId.getOrDefault(user.getId(), List.of())
                ))
                .toList();
        return new PageResponse<>(resolveUserPageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public AdminUserDetailVo userDetail(Long userId) {
        SysUserEntity user = requireUser(userId);
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleEntity>()
                        .eq(SysUserRoleEntity::getUserId, userId))
                .stream()
                .map(SysUserRoleEntity::getRoleId)
                .distinct()
                .toList();
        List<AdminRoleOptionVo> roleOptions = loadRoleOptions();
        return new AdminUserDetailVo(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getStatus(),
                user.getSuperAdmin(),
                roleIds,
                roleOptions
        );
    }

    @Override
    public Long saveUser(AdminUserSaveDto saveDto) {
        if (saveDto == null || !StringUtils.hasText(saveDto.username()) || !StringUtils.hasText(saveDto.nickname())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        boolean creating = saveDto.id() == null;
        SysUserEntity entity = creating ? new SysUserEntity() : requireUser(saveDto.id());
        ensureUsernameUnique(saveDto.username().trim(), saveDto.id());
        if (creating && !StringUtils.hasText(saveDto.password())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        entity.setUsername(saveDto.username().trim());
        entity.setNickname(saveDto.nickname().trim());
        entity.setStatus(saveDto.status() == null ? 1 : saveDto.status());
        entity.setSuperAdmin(saveDto.superAdmin() == null ? 0 : saveDto.superAdmin());
        if (StringUtils.hasText(saveDto.password())) {
            entity.setPassword(passwordEncoder.encode(saveDto.password()));
        }
        if (creating) {
            sysUserMapper.insert(entity);
        } else {
            sysUserMapper.updateById(entity);
        }
        replaceUserRoles(entity.getId(), saveDto.roleIds());
        return entity.getId();
    }

    @Override
    public PageResponse<AdminRoleListItemVo> listRoles(AdminRoleQueryDto queryDto) {
        Page<SysRoleEntity> page = new Page<>(
                queryDto == null || queryDto.pageNo() == null ? 1 : queryDto.pageNo(),
                queryDto == null || queryDto.pageSize() == null ? 20 : queryDto.pageSize()
        );
        LambdaQueryWrapper<SysRoleEntity> wrapper = new LambdaQueryWrapper<SysRoleEntity>()
                .eq(queryDto != null && queryDto.status() != null, SysRoleEntity::getStatus, queryDto.status())
                .and(queryDto != null && StringUtils.hasText(queryDto.keyword()), q -> q
                        .like(SysRoleEntity::getRoleName, queryDto.keyword())
                        .or()
                        .like(SysRoleEntity::getRoleKey, queryDto.keyword()))
                .orderByDesc(SysRoleEntity::getId);
        Page<SysRoleEntity> resultPage = sysRoleMapper.selectPage(page, wrapper);
        Map<Long, Long> menuCountMap = loadMenuCountByRoleIds(resultPage.getRecords().stream().map(SysRoleEntity::getId).toList());
        List<AdminRoleListItemVo> records = resultPage.getRecords().stream()
                .map(role -> new AdminRoleListItemVo(
                        role.getId(),
                        role.getRoleName(),
                        role.getRoleKey(),
                        role.getStatus(),
                        menuCountMap.getOrDefault(role.getId(), 0L)
                ))
                .toList();
        return new PageResponse<>(resolveRolePageTotal(resultPage.getTotal(), wrapper, records.size()), records);
    }

    @Override
    public AdminRoleDetailVo roleDetail(Long roleId) {
        SysRoleEntity role = requireRole(roleId);
        List<Long> menuIds = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuEntity>()
                        .eq(SysRoleMenuEntity::getRoleId, roleId))
                .stream()
                .map(SysRoleMenuEntity::getMenuId)
                .distinct()
                .toList();
        return new AdminRoleDetailVo(
                role.getId(),
                role.getRoleName(),
                role.getRoleKey(),
                role.getStatus(),
                menuIds,
                loadMenuOptions()
        );
    }

    @Override
    public Long saveRole(AdminRoleSaveDto saveDto) {
        if (saveDto == null || !StringUtils.hasText(saveDto.roleName()) || !StringUtils.hasText(saveDto.roleKey())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        boolean creating = saveDto.id() == null;
        SysRoleEntity entity = creating ? new SysRoleEntity() : requireRole(saveDto.id());
        ensureRoleKeyUnique(saveDto.roleKey().trim(), saveDto.id());
        entity.setRoleName(saveDto.roleName().trim());
        entity.setRoleKey(saveDto.roleKey().trim());
        entity.setStatus(saveDto.status() == null ? 1 : saveDto.status());
        if (creating) {
            sysRoleMapper.insert(entity);
        } else {
            sysRoleMapper.updateById(entity);
        }
        replaceRoleMenus(entity.getId(), saveDto.menuIds());
        return entity.getId();
    }

    @Override
    public List<AdminMenuListItemVo> listMenus(AdminMenuQueryDto queryDto) {
        LambdaQueryWrapper<SysMenuEntity> wrapper = new LambdaQueryWrapper<SysMenuEntity>()
                .eq(queryDto != null && queryDto.status() != null, SysMenuEntity::getStatus, queryDto.status())
                .eq(queryDto != null && StringUtils.hasText(queryDto.menuType()), SysMenuEntity::getMenuType, queryDto.menuType())
                .and(queryDto != null && StringUtils.hasText(queryDto.keyword()), q -> q
                        .like(SysMenuEntity::getMenuName, queryDto.keyword())
                        .or()
                        .like(SysMenuEntity::getRoutePath, queryDto.keyword())
                        .or()
                        .like(SysMenuEntity::getPermKey, queryDto.keyword()))
                .orderByAsc(SysMenuEntity::getSortNo)
                .orderByAsc(SysMenuEntity::getId);
        List<SysMenuEntity> menus = sysMenuMapper.selectList(wrapper);
        Map<Long, List<SysMenuEntity>> childrenMap = menus.stream()
                .collect(Collectors.groupingBy(menu -> menu.getParentId() == null ? 0L : menu.getParentId()));
        return buildMenuItems(childrenMap, 0L);
    }

    @Override
    public AdminMenuDetailVo menuDetail(Long menuId) {
        SysMenuEntity menu = requireMenu(menuId);
        return toMenuDetail(menu);
    }

    @Override
    public Long saveMenu(AdminMenuSaveDto saveDto) {
        if (saveDto == null || !StringUtils.hasText(saveDto.menuName()) || !StringUtils.hasText(saveDto.menuType())) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
        boolean creating = saveDto.id() == null;
        SysMenuEntity entity = creating ? new SysMenuEntity() : requireMenu(saveDto.id());
        entity.setParentId(saveDto.parentId() == null ? 0L : saveDto.parentId());
        entity.setMenuName(saveDto.menuName().trim());
        entity.setMenuType(saveDto.menuType().trim());
        entity.setRoutePath(trimToNull(saveDto.routePath()));
        entity.setComponentPath(trimToNull(saveDto.componentPath()));
        entity.setPermKey(trimToNull(saveDto.permKey()));
        entity.setIcon(trimToNull(saveDto.icon()));
        entity.setVisible(saveDto.visible() == null ? 1 : saveDto.visible());
        entity.setStatus(saveDto.status() == null ? 1 : saveDto.status());
        entity.setSortNo(saveDto.sortNo() == null ? 1 : saveDto.sortNo());
        if (creating) {
            sysMenuMapper.insert(entity);
        } else {
            sysMenuMapper.updateById(entity);
        }
        return entity.getId();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private long resolveUserPageTotal(long total,
                                      LambdaQueryWrapper<SysUserEntity> wrapper,
                                      int recordSize) {
        if (total > 0) {
            return total;
        }
        long counted = sysUserMapper.selectCount(wrapper);
        return counted > 0 ? counted : recordSize;
    }

    private long resolveRolePageTotal(long total,
                                      LambdaQueryWrapper<SysRoleEntity> wrapper,
                                      int recordSize) {
        if (total > 0) {
            return total;
        }
        long counted = sysRoleMapper.selectCount(wrapper);
        return counted > 0 ? counted : recordSize;
    }

    private void ensureUsernameUnique(String username, Long currentId) {
        SysUserEntity existing = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getUsername, username));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private void ensureRoleKeyUnique(String roleKey, Long currentId) {
        SysRoleEntity existing = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRoleEntity>()
                .eq(SysRoleEntity::getRoleKey, roleKey));
        if (existing != null && (currentId == null || !existing.getId().equals(currentId))) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID);
        }
    }

    private void replaceUserRoles(Long userId, List<Long> roleIds) {
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleEntity>()
                .eq(SysUserRoleEntity::getUserId, userId));
        for (Long roleId : new LinkedHashSet<>(roleIds == null ? List.<Long>of() : roleIds)) {
            requireRole(roleId);
            sysUserRoleMapper.insert(new SysUserRoleEntity(userId, roleId));
        }
    }

    private void replaceRoleMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuEntity>()
                .eq(SysRoleMenuEntity::getRoleId, roleId));
        for (Long menuId : new LinkedHashSet<>(menuIds == null ? List.<Long>of() : menuIds)) {
            requireMenu(menuId);
            sysRoleMenuMapper.insert(new SysRoleMenuEntity(roleId, menuId));
        }
    }

    private List<AdminRoleOptionVo> loadRoleOptions() {
        return sysRoleMapper.selectList(new LambdaQueryWrapper<SysRoleEntity>()
                        .eq(SysRoleEntity::getStatus, 1)
                        .orderByAsc(SysRoleEntity::getId))
                .stream()
                .map(role -> new AdminRoleOptionVo(role.getId(), role.getRoleName(), role.getRoleKey()))
                .toList();
    }

    private List<AdminMenuOptionVo> loadMenuOptions() {
        return sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenuEntity>()
                        .eq(SysMenuEntity::getStatus, 1)
                        .orderByAsc(SysMenuEntity::getSortNo)
                        .orderByAsc(SysMenuEntity::getId))
                .stream()
                .map(menu -> new AdminMenuOptionVo(menu.getId(), menu.getParentId(), menu.getMenuName(), menu.getMenuType()))
                .toList();
    }

    private Map<Long, List<String>> loadRoleNamesByUserIds(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        List<SysUserRoleEntity> userRoles = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleEntity>()
                .in(SysUserRoleEntity::getUserId, userIds));
        if (userRoles.isEmpty()) {
            return Map.of();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRoleEntity::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, SysRoleEntity> roleMap = sysRoleMapper.selectBatchIds(roleIds).stream()
                .collect(Collectors.toMap(SysRoleEntity::getId, role -> role));
        return userRoles.stream().collect(Collectors.groupingBy(
                SysUserRoleEntity::getUserId,
                Collectors.mapping(userRole -> {
                    SysRoleEntity role = roleMap.get(userRole.getRoleId());
                    return role == null ? null : role.getRoleName();
                }, Collectors.filtering(StringUtils::hasText, Collectors.toList()))
        ));
    }

    private Map<Long, Long> loadMenuCountByRoleIds(List<Long> roleIds) {
        if (roleIds.isEmpty()) {
            return Map.of();
        }
        return sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuEntity>()
                        .in(SysRoleMenuEntity::getRoleId, roleIds))
                .stream()
                .collect(Collectors.groupingBy(SysRoleMenuEntity::getRoleId, Collectors.counting()));
    }

    private List<AdminMenuListItemVo> buildMenuItems(Map<Long, List<SysMenuEntity>> childrenMap, Long parentId) {
        return childrenMap.getOrDefault(parentId, List.of()).stream()
                .sorted(Comparator.comparing(SysMenuEntity::getSortNo, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(SysMenuEntity::getId))
                .map(menu -> new AdminMenuListItemVo(
                        menu.getId(),
                        menu.getParentId(),
                        menu.getMenuName(),
                        menu.getMenuType(),
                        menu.getRoutePath(),
                        menu.getComponentPath(),
                        menu.getPermKey(),
                        menu.getIcon(),
                        menu.getVisible(),
                        menu.getStatus(),
                        menu.getSortNo(),
                        buildMenuItems(childrenMap, menu.getId())
                ))
                .toList();
    }

    private AdminMenuDetailVo toMenuDetail(SysMenuEntity menu) {
        return new AdminMenuDetailVo(
                menu.getId(),
                menu.getParentId(),
                menu.getMenuName(),
                menu.getMenuType(),
                menu.getRoutePath(),
                menu.getComponentPath(),
                menu.getPermKey(),
                menu.getIcon(),
                menu.getVisible(),
                menu.getStatus(),
                menu.getSortNo()
        );
    }

    private SysUserEntity requireUser(Long userId) {
        SysUserEntity user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCodeEnum.ADMIN_USER_NOT_FOUND);
        }
        return user;
    }

    private SysRoleEntity requireRole(Long roleId) {
        SysRoleEntity role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCodeEnum.ADMIN_ROLE_NOT_FOUND);
        }
        return role;
    }

    private SysMenuEntity requireMenu(Long menuId) {
        SysMenuEntity menu = sysMenuMapper.selectById(menuId);
        if (menu == null) {
            throw new BizException(ErrorCodeEnum.ADMIN_MENU_NOT_FOUND);
        }
        return menu;
    }
}
