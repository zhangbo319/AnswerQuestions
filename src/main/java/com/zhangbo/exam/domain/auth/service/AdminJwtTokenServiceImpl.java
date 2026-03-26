package com.zhangbo.exam.domain.auth.service;

import com.zhangbo.exam.common.config.AdminAuthProperties;
import com.zhangbo.exam.common.enums.ErrorCodeEnum;
import com.zhangbo.exam.common.exception.BizException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Arrays;

@Service
public class AdminJwtTokenServiceImpl implements AdminJwtTokenService {

    private final AdminAuthProperties adminAuthProperties;

    public AdminJwtTokenServiceImpl(AdminAuthProperties adminAuthProperties) {
        this.adminAuthProperties = adminAuthProperties;
    }

    @Override
    public String generateToken(Long userId, String username, boolean superAdmin) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(getExpireSeconds());
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("superAdmin", superAdmin)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(buildSecretKey())
                .compact();
    }

    @Override
    public Long parseUserId(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(buildSecretKey()).build().parseSignedClaims(token).getPayload();
            return Long.valueOf(claims.getSubject());
        } catch (Exception exception) {
            throw new BizException(ErrorCodeEnum.ADMIN_AUTH_TOKEN_INVALID);
        }
    }

    @Override
    public long getExpireSeconds() {
        return adminAuthProperties.getTokenExpireMinutes() * 60;
    }

    private SecretKey buildSecretKey() {
        byte[] source = adminAuthProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = source.length >= 32 ? Arrays.copyOf(source, source.length) : Arrays.copyOf(source, 32);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
