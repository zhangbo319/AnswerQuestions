package com.zhangbo.exam.admin.vo;

import java.util.List;

public record SessionPublishCheckVo(
        boolean pass,
        List<String> errors
) {
}
