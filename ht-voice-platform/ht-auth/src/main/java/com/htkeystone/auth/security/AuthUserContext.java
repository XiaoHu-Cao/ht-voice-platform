package com.htkeystone.auth.security;

import lombok.Builder;
import lombok.Getter;

/**
 * 当前登录用户上下文（ThreadLocal）。
 *
 * @author Xiaohu
 */
@Getter
@Builder
public class AuthUserContext {

    private final Long userId;
    private final String tenantId;
    private final String username;

    private static final ThreadLocal<AuthUserContext> HOLDER = new ThreadLocal<>();

    public static void set(AuthUserContext context) {
        HOLDER.set(context);
    }

    public static AuthUserContext get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
