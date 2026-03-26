package com.zhangbo.exam.domain.session.service;

import com.zhangbo.exam.admin.dto.SessionCloseDto;
import com.zhangbo.exam.admin.dto.SessionAccessLogQueryDto;
import com.zhangbo.exam.admin.dto.SessionPublishCheckDto;
import com.zhangbo.exam.admin.dto.SessionPublishDto;
import com.zhangbo.exam.admin.dto.SessionQueryDto;
import com.zhangbo.exam.admin.dto.SessionSaveDto;
import com.zhangbo.exam.admin.vo.SessionActionResultVo;
import com.zhangbo.exam.admin.vo.SessionAccessLogListItemVo;
import com.zhangbo.exam.admin.vo.SessionDetailVo;
import com.zhangbo.exam.admin.vo.SessionListItemVo;
import com.zhangbo.exam.admin.vo.SessionPublishCheckVo;
import com.zhangbo.exam.common.api.PageResponse;

public interface SessionService {

    PageResponse<SessionListItemVo> list(SessionQueryDto queryDto);

    SessionDetailVo detail(Long sessionId);

    PageResponse<SessionAccessLogListItemVo> listAccessLogs(SessionAccessLogQueryDto queryDto);

    SessionPublishCheckVo publishCheck(SessionPublishCheckDto publishCheckDto);

    Long save(SessionSaveDto saveDto);

    SessionActionResultVo publish(SessionPublishDto publishDto);

    SessionActionResultVo close(SessionCloseDto closeDto);
}
