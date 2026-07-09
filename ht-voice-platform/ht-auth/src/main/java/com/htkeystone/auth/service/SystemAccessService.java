package com.htkeystone.auth.service;

import com.htkeystone.auth.domain.SysRoleEntity;
import com.htkeystone.auth.mapper.SysRoleMapper;
import com.htkeystone.auth.security.AuthUserContext;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 系统管理接口权限校验（仅 ROLE_ADMIN 可访问）。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class SystemAccessService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final SysRoleMapper sysRoleMapper;

    public AuthUserContext requireAdmin() {
        AuthUserContext context = AuthUserContext.get();
        if (context == null) {
            throw new BusinessException(401, "未登录");
        }
        boolean admin = sysRoleMapper.selectByUserId(context.getTenantId(), context.getUserId()).stream()
                .map(SysRoleEntity::getRoleKey)
                .anyMatch(ROLE_ADMIN::equals);
        if (!admin) {
            throw new BusinessException(403, "无系统管理权限");
        }
        return context;
    }

    public String tenantId(AuthUserContext context) {
        return context.getTenantId();
    }
}
