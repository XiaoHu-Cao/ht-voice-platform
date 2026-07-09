package com.htkeystone.auth.security;

import com.htkeystone.auth.web.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 鉴权过滤器：解析 Bearer Token 并写入 {@link AuthUserContext}。
 *
 * @author Xiaohu
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final GlobalExceptionHandler globalExceptionHandler;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                globalExceptionHandler.writeError(response, 401, "未登录或 Token 无效");
                return;
            }
            String token = authorization.substring(7).trim();
            AuthUserContext context = jwtTokenProvider.parseToken(token);
            if (context == null) {
                globalExceptionHandler.writeError(response, 401, "Token 已过期或无效");
                return;
            }
            AuthUserContext.set(context);
            filterChain.doFilter(request, response);
        } finally {
            AuthUserContext.clear();
        }
    }
}
