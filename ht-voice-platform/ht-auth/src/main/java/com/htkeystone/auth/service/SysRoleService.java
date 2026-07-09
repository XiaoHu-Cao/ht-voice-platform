package com.htkeystone.auth.service;

import com.htkeystone.auth.domain.SysRoleEntity;
import com.htkeystone.auth.dto.system.RoleSaveRequest;
import com.htkeystone.auth.dto.system.RoleVO;
import com.htkeystone.auth.mapper.SysRoleMapper;
import com.htkeystone.auth.mapper.SysRoleMenuMapper;
import com.htkeystone.auth.mapper.SysUserRoleMapper;
import com.htkeystone.auth.security.AuthUserContext;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 系统角色管理。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class SysRoleService {

    private static final Set<String> PROTECTED_KEYS = Set.of("ROLE_ADMIN", "ROLE_OPERATOR");
    private static final short STATUS_NORMAL = 1;

    private final SystemAccessService systemAccessService;
    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    @Transactional(readOnly = true)
    public List<RoleVO> listRoles() {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        return sysRoleMapper.selectAll(systemAccessService.tenantId(ctx)).stream()
                .map(this::toRoleVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleVO getRole(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        return toRoleVO(requireRole(id, systemAccessService.tenantId(ctx)));
    }

    @Transactional
    public RoleVO createRole(RoleSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        if (sysRoleMapper.selectByRoleKey(tenantId, request.getRoleKey()) != null) {
            throw new BusinessException(400, "角色标识已存在");
        }

        SysRoleEntity entity = new SysRoleEntity();
        entity.setTenantId(tenantId);
        entity.setRoleName(request.getRoleName());
        entity.setRoleKey(request.getRoleKey());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setDataScope(request.getDataScope() == null ? 1 : request.getDataScope());
        entity.setStatus(request.getStatus() == null ? STATUS_NORMAL : request.getStatus());
        entity.setRemark(request.getRemark());
        sysRoleMapper.insert(entity);

        saveMenus(entity.getId(), request.getMenuIds());
        return toRoleVO(requireRole(entity.getId(), tenantId));
    }

    @Transactional
    public RoleVO updateRole(Long id, RoleSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        SysRoleEntity role = requireRole(id, tenantId);

        SysRoleEntity duplicate = sysRoleMapper.selectByRoleKey(tenantId, request.getRoleKey());
        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new BusinessException(400, "角色标识已存在");
        }

        role.setRoleName(request.getRoleName());
        role.setRoleKey(request.getRoleKey());
        role.setSortOrder(request.getSortOrder() == null ? role.getSortOrder() : request.getSortOrder());
        role.setDataScope(request.getDataScope() == null ? role.getDataScope() : request.getDataScope());
        if (request.getStatus() != null) {
            role.setStatus(request.getStatus());
        }
        role.setRemark(request.getRemark());
        sysRoleMapper.update(role);

        saveMenus(id, request.getMenuIds());
        return toRoleVO(requireRole(id, tenantId));
    }

    @Transactional
    public void deleteRole(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        SysRoleEntity role = requireRole(id, tenantId);
        if (PROTECTED_KEYS.contains(role.getRoleKey())) {
            throw new BusinessException(400, "内置角色不可删除");
        }
        if (sysUserRoleMapper.countByRoleId(id) > 0) {
            throw new BusinessException(400, "角色已分配给用户，无法删除");
        }
        sysRoleMenuMapper.deleteByRoleId(id);
        sysRoleMapper.deleteById(id, tenantId);
    }

    private void saveMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.batchInsert(roleId, menuIds);
        }
    }

    private SysRoleEntity requireRole(Long id, String tenantId) {
        SysRoleEntity role = sysRoleMapper.selectById(id, tenantId);
        if (role == null) {
            throw new BusinessException(404, "角色不存在");
        }
        return role;
    }

    private RoleVO toRoleVO(SysRoleEntity role) {
        return RoleVO.builder()
                .id(role.getId())
                .roleName(role.getRoleName())
                .roleKey(role.getRoleKey())
                .sortOrder(role.getSortOrder())
                .dataScope(role.getDataScope())
                .status(role.getStatus())
                .menuIds(sysRoleMenuMapper.selectMenuIdsByRoleId(role.getId()))
                .createdAt(role.getCreatedAt())
                .remark(role.getRemark())
                .build();
    }
}
