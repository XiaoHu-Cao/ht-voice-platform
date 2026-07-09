package com.htkeystone.auth.config;

import com.htkeystone.auth.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Web 过滤器注册。
 *
 * @author Xiaohu
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtFilterRegistration() {
        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(jwtAuthFilter);
        registration.addUrlPatterns(
                "/api/v1/auth/me",
                "/api/v1/auth/menus",
                "/api/v1/auth/permissions",
                "/api/v1/auth/logout",
                "/api/v1/system/users",
                "/api/v1/system/users/*",
                "/api/v1/system/roles",
                "/api/v1/system/roles/*",
                "/api/v1/system/menus",
                "/api/v1/system/menus/*",
                "/api/v1/system/depts",
                "/api/v1/system/depts/*"
        );
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}
