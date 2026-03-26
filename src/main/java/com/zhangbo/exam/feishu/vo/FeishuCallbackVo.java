package com.zhangbo.exam.feishu.vo;

public record FeishuCallbackVo(
        String sessionCode,
        String openId,
        boolean loggedIn
) {
}
