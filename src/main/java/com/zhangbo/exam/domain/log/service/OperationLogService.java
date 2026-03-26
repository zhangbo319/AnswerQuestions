package com.zhangbo.exam.domain.log.service;

import com.zhangbo.exam.admin.dto.OperationLogQueryDto;
import com.zhangbo.exam.admin.vo.OperationLogListItemVo;
import com.zhangbo.exam.common.api.PageResponse;

public interface OperationLogService {

    PageResponse<OperationLogListItemVo> list(OperationLogQueryDto queryDto);
}
