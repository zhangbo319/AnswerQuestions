package com.zhangbo.exam.domain.auth.service;

import com.zhangbo.exam.admin.dto.AdminLoginDto;
import com.zhangbo.exam.admin.vo.AdminCurrentUserVo;
import com.zhangbo.exam.admin.vo.AdminLoginVo;
import com.zhangbo.exam.admin.vo.AdminMenuTreeVo;

import java.util.List;

public interface AdminAuthService {

    AdminLoginVo login(AdminLoginDto loginDto);

    AdminCurrentUserVo currentUser(Long userId);

    List<AdminMenuTreeVo> menuTree(Long userId);
}
