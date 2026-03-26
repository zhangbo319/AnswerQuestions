package com.zhangbo.exam.feishu.service;

public record FeishuUserInfo(
        String openId,
        String userId,
        String unionId,
        String tenantKey,
        String name,
        String employeeNo
) {
}
