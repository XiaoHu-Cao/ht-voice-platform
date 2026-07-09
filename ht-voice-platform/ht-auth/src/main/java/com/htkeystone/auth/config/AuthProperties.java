package com.htkeystone.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 认证模块配置。
 *
 * @author Xiaohu
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ht.auth")
public class AuthProperties {

    private Jwt jwt = new Jwt();

    @Data
    public static class Jwt {
        /** JWT 签名密钥（生产环境必须替换） */
        private String secret = "ht-voice-agent-jwt-secret-change-in-production";
        /** Token 有效期（小时） */
        private int expireHours = 24;
    }
}
