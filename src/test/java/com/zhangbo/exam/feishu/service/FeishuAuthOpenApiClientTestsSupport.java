package com.zhangbo.exam.feishu.service;

final class FeishuAuthOpenApiClientTestsSupport {

    private FeishuAuthOpenApiClientTestsSupport() {
    }

    static FeishuAccessTokenInfo tokenInfo() {
        return new FeishuAccessTokenInfo("user_access_token_001");
    }

    static FeishuUserInfo userInfo() {
        return new FeishuUserInfo("ou_001", "u_001", "union_001", "tenant_001", "张三", "10001");
    }
}
