package com.htkeystone.auth.security;

import com.htkeystone.auth.config.AuthProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * JWT 签发与解析。
 *
 * @author Xiaohu
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_TENANT_ID = "tid";
    private static final String CLAIM_USERNAME = "uname";

    private final AuthProperties authProperties;

    /**
     * 签发访问 Token。
     */
    public String createToken(Long userId, String tenantId, String username) {
        Instant now = Instant.now();
        Instant expireAt = now.plus(authProperties.getJwt().getExpireHours(), ChronoUnit.HOURS);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_TENANT_ID, tenantId)
                .claim(CLAIM_USERNAME, username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(signingKey())
                .compact();
    }

    /**
     * 解析 Token，失败返回 null。
     */
    public AuthUserContext parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long userId = claims.get(CLAIM_USER_ID, Long.class);
            String tenantId = claims.get(CLAIM_TENANT_ID, String.class);
            String username = claims.get(CLAIM_USERNAME, String.class);
            if (userId == null || tenantId == null || username == null) {
                return null;
            }
            return AuthUserContext.builder()
                    .userId(userId)
                    .tenantId(tenantId)
                    .username(username)
                    .build();
        } catch (Exception ex) {
            return null;
        }
    }

    public long expireSeconds() {
        return authProperties.getJwt().getExpireHours() * 3600L;
    }

    private SecretKey signingKey() {
        byte[] keyBytes = authProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
