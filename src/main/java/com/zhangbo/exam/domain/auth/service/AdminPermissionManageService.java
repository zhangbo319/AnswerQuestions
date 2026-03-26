package com.zhangbo.exam.domain.auth.service;

import com.zhangbo.exam.admin.dto.AdminMenuQueryDto;
import com.zhangbo.exam.admin.dto.AdminMenuSaveDto;
import com.zhangbo.exam.admin.dto.AdminRoleQueryDto;
import com.zhangbo.exam.admin.dto.AdminRoleSaveDto;
import com.zhangbo.exam.admin.dto.AdminUserQueryDto;
import com.zhangbo.exam.admin.dto.AdminUserSaveDto;
import com.zhangbo.exam.admin.vo.AdminMenuDetailVo;
import com.zhangbo.exam.admin.vo.AdminMenuListItemVo;
import com.zhangbo.exam.admin.vo.AdminRoleDetailVo;
import com.zhangbo.exam.admin.vo.AdminRoleListItemVo;
import com.zhangbo.exam.admin.vo.AdminUserDetailVo;
import com.zhangbo.exam.admin.vo.AdminUserListItemVo;
import com.zhangbo.exam.common.api.PageResponse;

import java.util.List;

public interface AdminPermissionManageService {

    PageResponse<AdminUserListItemVo> listUsers(AdminUserQueryDto queryDto);

    AdminUserDetailVo userDetail(Long userId);

    Long saveUser(AdminUserSaveDto saveDto);

    PageResponse<AdminRoleListItemVo> listRoles(AdminRoleQueryDto queryDto);

    AdminRoleDetailVo roleDetail(Long roleId);

    Long saveRole(AdminRoleSaveDto saveDto);

    List<AdminMenuListItemVo> listMenus(AdminMenuQueryDto queryDto);

    AdminMenuDetailVo menuDetail(Long menuId);

    Long saveMenu(AdminMenuSaveDto saveDto);
}
