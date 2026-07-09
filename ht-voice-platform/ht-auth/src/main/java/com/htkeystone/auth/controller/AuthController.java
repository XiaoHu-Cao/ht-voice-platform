package com.htkeystone.auth.controller;

import com.htkeystone.auth.dto.LoginRequest;
import com.htkeystone.auth.dto.LoginResponse;
import com.htkeystone.auth.dto.MenuTreeVO;
import com.htkeystone.auth.dto.UserProfileVO;
import com.htkeystone.auth.service.AuthService;
import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 认证登录 REST API。
 * <p>
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Tag(name = "认证授权", description = "登录、用户信息、菜单与权限（RBAC）")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String DEFAULT_TENANT = "default";

    private final AuthService authService;

    @Operation(summary = "用户登录", description = "校验用户名密码，返回 JWT Token 与用户 RBAC 信息")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        return ApiResponse.ok(authService.login(resolveTenant(tenantId), request, httpRequest));
    }

    @Operation(summary = "退出登录", description = "无状态 JWT，客户端删除 Token 即可；服务端记录退出事件")
    @PostMapping("/logout")
    public ApiResponse<Map<String, Boolean>> logout() {
        return ApiResponse.ok(Map.of("loggedOut", true), "退出成功");
    }

    @Operation(summary = "当前用户信息", description = "需 Bearer Token，返回角色、部门、权限列表")
    @GetMapping("/me")
    public ApiResponse<UserProfileVO> me() {
        return ApiResponse.ok(authService.currentUser());
    }

    @Operation(summary = "当前用户菜单树", description = "返回前端路由菜单（目录+菜单，不含按钮）")
    @GetMapping("/menus")
    public ApiResponse<List<MenuTreeVO>> menus() {
        return ApiResponse.ok(authService.currentUserMenus());
    }

    @Operation(summary = "当前用户权限标识", description = "返回 perms 列表，含按钮级权限")
    @GetMapping("/permissions")
    public ApiResponse<List<String>> permissions() {
        return ApiResponse.ok(authService.currentUserPermissions());
    }

    private String resolveTenant(String tenantId) {
        return (tenantId == null || tenantId.isBlank()) ? DEFAULT_TENANT : tenantId;
    }
}
