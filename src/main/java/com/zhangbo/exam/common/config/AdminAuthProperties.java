package com.zhangbo.exam.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "admin.auth")
public class AdminAuthProperties {

    private String jwtSecret = "answer-questions-admin-jwt-secret-default-2026";
    private long tokenExpireMinutes = 120L;
    private String initAdminUsername = "admin";
    private String initAdminPassword = "Admin@123456";
    private String initAdminNickname = "超级管理员";

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public long getTokenExpireMinutes() {
        return tokenExpireMinutes;
    }

    public void setTokenExpireMinutes(long tokenExpireMinutes) {
        this.tokenExpireMinutes = tokenExpireMinutes;
    }

    public String getInitAdminUsername() {
        return initAdminUsername;
    }

    public void setInitAdminUsername(String initAdminUsername) {
        this.initAdminUsername = initAdminUsername;
    }

    public String getInitAdminPassword() {
        return initAdminPassword;
    }

    public void setInitAdminPassword(String initAdminPassword) {
        this.initAdminPassword = initAdminPassword;
    }

    public String getInitAdminNickname() {
        return initAdminNickname;
    }

    public void setInitAdminNickname(String initAdminNickname) {
        this.initAdminNickname = initAdminNickname;
    }
}
