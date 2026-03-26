package com.zhangbo.exam.domain.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhangbo.exam.common.config.AdminAuthProperties;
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
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnBean(DataSource.class)
public class AdminAuthDataInitializer implements ApplicationRunner {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final AdminAuthProperties adminAuthProperties;
    private final BCryptPasswordEncoder passwordEncoder;

    public AdminAuthDataInitializer(SysUserMapper sysUserMapper,
                                    SysRoleMapper sysRoleMapper,
                                    SysMenuMapper sysMenuMapper,
                                    SysUserRoleMapper sysUserRoleMapper,
                                    SysRoleMenuMapper sysRoleMenuMapper,
                                    AdminAuthProperties adminAuthProperties,
                                    BCryptPasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysMenuMapper = sysMenuMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.adminAuthProperties = adminAuthProperties;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        SysRoleEntity superRole = ensureSuperRole();
        SysUserEntity adminUser = ensureAdminUser();
        ensureUserRole(adminUser.getId(), superRole.getId());
        ensureMenusAndGrant(superRole.getId());
    }

    private SysRoleEntity ensureSuperRole() {
        SysRoleEntity role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRoleEntity>()
                .eq(SysRoleEntity::getRoleKey, "super_admin"));
        if (role != null) {
            return role;
        }
        role = new SysRoleEntity();
        role.setRoleName("超级管理员");
        role.setRoleKey("super_admin");
        role.setStatus(1);
        sysRoleMapper.insert(role);
        return role;
    }

    private SysUserEntity ensureAdminUser() {
        SysUserEntity user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getUsername, adminAuthProperties.getInitAdminUsername()));
        if (user != null) {
            return user;
        }
        user = new SysUserEntity();
        user.setUsername(adminAuthProperties.getInitAdminUsername());
        user.setPassword(passwordEncoder.encode(adminAuthProperties.getInitAdminPassword()));
        user.setNickname(adminAuthProperties.getInitAdminNickname());
        user.setStatus(1);
        user.setSuperAdmin(1);
        sysUserMapper.insert(user);
        return user;
    }

    private void ensureUserRole(Long userId, Long roleId) {
        Long count = sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRoleEntity>()
                .eq(SysUserRoleEntity::getUserId, userId)
                .eq(SysUserRoleEntity::getRoleId, roleId));
        if (count != null && count > 0) {
            return;
        }
        sysUserRoleMapper.insert(new SysUserRoleEntity(userId, roleId));
    }

    private void ensureMenusAndGrant(Long roleId) {
        List<SysMenuEntity> menus = new ArrayList<>();
        menus.add(menu(0L, "任务中心", "menu", "/admin/tasks", "AdminTaskCenterView", "task:center:view", "dashboard", 1));
        menus.add(menu(0L, "场次管理", "menu", "/admin/sessions", "AdminSessionListView", "session:list", "calendar", 2));
        menus.add(menu(0L, "题库管理", "menu", "/admin/question-banks", "AdminQuestionBankListView", "questionbank:list", "database", 3));
        menus.add(menu(0L, "试卷管理", "menu", "/admin/papers", "AdminPaperListView", "paper:list", "files", 4));
        menus.add(menu(0L, "报表管理", "menu", "/admin/export-jobs", "AdminExportJobListView", "report:export", "chart", 5));
        menus.add(menu(0L, "评分管理", "menu", "/admin/reviews", "AdminReviewListView", "review:list", "edit", 6));
        menus.add(menu(0L, "发卡批次", "menu", "/admin/send-card-batches", "AdminSendCardBatchListView", "sendcard:batch:list", "send", 7));
        menus.add(menu(0L, "导入任务", "menu", "/admin/import-jobs", "AdminImportJobListView", "importjob:list", "upload", 8));
        menus.add(menu(0L, "分类字典", "menu", "/admin/categories", "AdminCategoryListView", "category:list", "tags", 9));
        menus.add(menu(0L, "用户管理", "menu", "/admin/system/users", "AdminUserListView", "system:user:list", "users", 10));
        menus.add(menu(0L, "角色管理", "menu", "/admin/system/roles", "AdminRoleListView", "system:role:list", "shield", 11));
        menus.add(menu(0L, "菜单管理", "menu", "/admin/system/menus", "AdminMenuListView", "system:menu:list", "menu", 12));
        menus.add(menu(0L, "操作日志", "menu", "/admin/operation-logs", "AdminPlaceholderView", "operationlog:list", "file-text", 13));

        Map<String, Long> parentMenuIds = new LinkedHashMap<>();
        for (SysMenuEntity menu : menus) {
            SysMenuEntity dbMenu = ensureMenu(menu);
            parentMenuIds.put(menu.getPermKey(), dbMenu.getId());
            ensureRoleMenu(roleId, dbMenu.getId());
        }

        List<SysMenuEntity> buttonMenus = new ArrayList<>();
        buttonMenus.add(menu(parentMenuIds.get("task:center:view"), "重试异常任务", "button", null, null, "task:center:retry", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("session:list"), "编辑场次", "button", null, null, "session:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("session:list"), "发布场次", "button", null, null, "session:publish", null, 2));
        buttonMenus.add(menu(parentMenuIds.get("session:list"), "关闭场次", "button", null, null, "session:close", null, 3));
        buttonMenus.add(menu(parentMenuIds.get("session:list"), "导入接收人", "button", null, null, "session:import", null, 4));
        buttonMenus.add(menu(parentMenuIds.get("session:list"), "发送卡片", "button", null, null, "session:send", null, 5));
        buttonMenus.add(menu(parentMenuIds.get("paper:list"), "编辑试卷", "button", null, null, "paper:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("paper:list"), "发布试卷", "button", null, null, "paper:publish", null, 2));
        buttonMenus.add(menu(parentMenuIds.get("paper:list"), "复制试卷版本", "button", null, null, "paper:copy", null, 3));
        buttonMenus.add(menu(parentMenuIds.get("questionbank:list"), "编辑题库", "button", null, null, "questionbank:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("questionbank:list"), "导入题库", "button", null, null, "questionbank:import", null, 2));
        buttonMenus.add(menu(parentMenuIds.get("questionbank:list"), "保存题目", "button", null, null, "questionbank:question:save", null, 3));
        buttonMenus.add(menu(parentMenuIds.get("category:list"), "编辑分类", "button", null, null, "category:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("system:user:list"), "编辑用户", "button", null, null, "system:user:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("system:role:list"), "编辑角色", "button", null, null, "system:role:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("system:menu:list"), "编辑菜单", "button", null, null, "system:menu:edit", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("report:export"), "刷新报表", "button", null, null, "report:refresh", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("review:list"), "提交评分", "button", null, null, "review:score", null, 1));
        buttonMenus.add(menu(parentMenuIds.get("review:list"), "查看评分历史", "button", null, null, "review:history", null, 2));
        buttonMenus.add(menu(parentMenuIds.get("review:list"), "打回复评", "button", null, null, "review:reopen", null, 3));

        for (SysMenuEntity buttonMenu : buttonMenus) {
            SysMenuEntity dbMenu = ensureMenu(buttonMenu);
            ensureRoleMenu(roleId, dbMenu.getId());
        }
    }

    private SysMenuEntity ensureMenu(SysMenuEntity menu) {
        LambdaQueryWrapper<SysMenuEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(menu.getRoutePath())) {
            wrapper.eq(SysMenuEntity::getRoutePath, menu.getRoutePath());
        } else {
            wrapper.eq(SysMenuEntity::getPermKey, menu.getPermKey());
        }
        SysMenuEntity dbMenu = sysMenuMapper.selectOne(wrapper);
        if (dbMenu != null) {
            return dbMenu;
        }
        sysMenuMapper.insert(menu);
        return menu;
    }

    private void ensureRoleMenu(Long roleId, Long menuId) {
        Long count = sysRoleMenuMapper.selectCount(new LambdaQueryWrapper<SysRoleMenuEntity>()
                .eq(SysRoleMenuEntity::getRoleId, roleId)
                .eq(SysRoleMenuEntity::getMenuId, menuId));
        if (count == null || count == 0) {
            sysRoleMenuMapper.insert(new SysRoleMenuEntity(roleId, menuId));
        }
    }

    private SysMenuEntity menu(Long parentId, String menuName, String menuType, String routePath, String componentPath, String permKey, String icon, int sortNo) {
        SysMenuEntity menu = new SysMenuEntity();
        menu.setParentId(parentId);
        menu.setMenuName(menuName);
        menu.setMenuType(menuType);
        menu.setRoutePath(routePath);
        menu.setComponentPath(componentPath);
        menu.setPermKey(permKey);
        menu.setIcon(icon);
        menu.setVisible(1);
        menu.setStatus(1);
        menu.setSortNo(sortNo);
        return menu;
    }
}
