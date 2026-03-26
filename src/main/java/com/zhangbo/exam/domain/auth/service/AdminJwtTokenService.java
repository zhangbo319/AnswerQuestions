package com.zhangbo.exam.domain.auth.service;

public interface AdminJwtTokenService {

    String generateToken(Long userId, String username, boolean superAdmin);

    Long parseUserId(String token);

    long getExpireSeconds();
}
