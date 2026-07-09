package com.htkeystone.auth.service;

import com.htkeystone.auth.domain.SysDeptEntity;
import com.htkeystone.auth.domain.SysMenuEntity;
import com.htkeystone.auth.domain.SysRoleEntity;
import com.htkeystone.auth.domain.SysUserEntity;
import com.htkeystone.auth.dto.LoginRequest;
import com.htkeystone.auth.dto.LoginResponse;
import com.htkeystone.auth.dto.MenuTreeVO;
import com.htkeystone.auth.dto.UserProfileVO;
import com.htkeystone.auth.mapper.SysDeptMapper;
import com.htkeystone.auth.mapper.SysMenuMapper;
import com.htkeystone.auth.mapper.SysRoleMapper;
import com.htkeystone.auth.mapper.SysUserMapper;
import com.htkeystone.auth.security.AuthUserContext;
import com.htkeystone.auth.security.JwtTokenProvider;
import com.htkeystone.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证与 RBAC 查询服务。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final short STATUS_NORMAL = 1;

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysMenuMapper sysMenuMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 用户登录：校验账号密码，签发 JWT，更新登录信息。
     */
    @Transactional
    public LoginResponse login(String tenantId, LoginRequest request, HttpServletRequest httpRequest) {
        SysUserEntity user = sysUserMapper.selectByTenantAndUsername(tenantId, request.getUsername(), STATUS_NORMAL);
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        String loginIp = resolveClientIp(httpRequest);
        LocalDateTime loginTime = LocalDateTime.now();
        sysUserMapper.updateLoginInfo(user.getId(), loginIp, loginTime);

        String token = jwtTokenProvider.createToken(user.getId(), tenantId, user.getUsername());
        UserProfileVO profile = buildUserProfile(user, tenantId);

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.expireSeconds())
                .user(profile)
                .build();
    }

    /**
     * 获取当前登录用户资料（含角色、部门、权限）。
     */
    @Transactional(readOnly = true)
    public UserProfileVO currentUser() {
        AuthUserContext context = requireContext();
        SysUserEntity user = sysUserMapper.selectByIdAndTenant(context.getUserId(), context.getTenantId(), STATUS_NORMAL);
        if (user == null) {
            throw new BusinessException(401, "用户不存在或已停用");
        }
        return buildUserProfile(user, context.getTenantId());
    }

    /**
     * 获取当前用户可见的路由菜单树（目录 + 菜单，不含按钮）。
     */
    @Transactional(readOnly = true)
    public List<MenuTreeVO> currentUserMenus() {
        AuthUserContext context = requireContext();
        List<SysMenuEntity> menus = sysMenuMapper.selectVisibleMenusByUserId(context.getTenantId(), context.getUserId());
        return buildMenuTree(menus.stream()
                .filter(menu -> !"F".equals(menu.getMenuType()))
                .toList());
    }

    /**
     * 获取当前用户权限标识列表（含按钮级 perms）。
     */
    @Transactional(readOnly = true)
    public List<String> currentUserPermissions() {
        AuthUserContext context = requireContext();
        return sysMenuMapper.selectPermissionsByUserId(context.getTenantId(), context.getUserId());
    }

    private UserProfileVO buildUserProfile(SysUserEntity user, String tenantId) {
        List<String> roleKeys = sysRoleMapper.selectByUserId(tenantId, user.getId()).stream()
                .filter(role -> role.getStatus() == STATUS_NORMAL)
                .map(SysRoleEntity::getRoleKey)
                .sorted()
                .toList();

        List<String> deptNames = sysDeptMapper.selectByUserId(tenantId, user.getId()).stream()
                .filter(dept -> dept.getStatus() == STATUS_NORMAL)
                .map(SysDeptEntity::getDeptName)
                .sorted()
                .toList();

        List<String> permissions = sysMenuMapper.selectPermissionsByUserId(tenantId, user.getId());

        return UserProfileVO.builder()
                .userId(user.getId())
                .tenantId(user.getTenantId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .roles(roleKeys)
                .depts(deptNames)
                .permissions(permissions)
                .build();
    }

    private List<MenuTreeVO> buildMenuTree(List<SysMenuEntity> menus) {
        Map<Long, MenuTreeVO> nodeMap = new LinkedHashMap<>();
        for (SysMenuEntity menu : menus) {
            nodeMap.put(menu.getId(), toMenuNode(menu));
        }

        List<MenuTreeVO> roots = new ArrayList<>();
        for (SysMenuEntity menu : menus) {
            MenuTreeVO node = nodeMap.get(menu.getId());
            if (menu.getParentId() == null || menu.getParentId() == 0L || !nodeMap.containsKey(menu.getParentId())) {
                roots.add(node);
            } else {
                nodeMap.get(menu.getParentId()).getChildren().add(node);
            }
        }

        sortMenuTree(roots);
        return roots;
    }

    private void sortMenuTree(List<MenuTreeVO> nodes) {
        nodes.sort(Comparator.comparing(MenuTreeVO::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(MenuTreeVO::getId));
        for (MenuTreeVO node : nodes) {
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                sortMenuTree(node.getChildren());
            }
        }
    }

    private MenuTreeVO toMenuNode(SysMenuEntity menu) {
        return MenuTreeVO.builder()
                .id(menu.getId())
                .parentId(menu.getParentId())
                .menuName(menu.getMenuName())
                .menuType(menu.getMenuType())
                .path(menu.getPath())
                .component(menu.getComponent())
                .perms(menu.getPerms())
                .icon(menu.getIcon())
                .sortOrder(menu.getSortOrder())
                .children(new ArrayList<>())
                .build();
    }

    private AuthUserContext requireContext() {
        AuthUserContext context = AuthUserContext.get();
        if (context == null) {
            throw new BusinessException(401, "未登录");
        }
        return context;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
