package com.zhangbo.exam.admin.vo;

import java.util.List;

public record PaperPublishCheckVo(
        boolean pass,
        List<String> errors
) {
}
