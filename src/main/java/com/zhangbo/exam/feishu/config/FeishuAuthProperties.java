package com.zhangbo.exam.feishu.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "feishu.auth")
public class FeishuAuthProperties {

    private String baseUrl = "https://accounts.feishu.cn/open-apis/authen/v1/index";
    private String appId = "cli_default";
    private String appSecret = "secret_default";
    private String tokenUrl = "https://open.feishu.cn/open-apis/authen/v2/oauth/token";
    private String userInfoUrl = "https://open.feishu.cn/open-apis/authen/v1/user_info";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String getTokenUrl() {
        return tokenUrl;
    }

    public void setTokenUrl(String tokenUrl) {
        this.tokenUrl = tokenUrl;
    }

    public String getUserInfoUrl() {
        return userInfoUrl;
    }

    public void setUserInfoUrl(String userInfoUrl) {
        this.userInfoUrl = userInfoUrl;
    }
}
