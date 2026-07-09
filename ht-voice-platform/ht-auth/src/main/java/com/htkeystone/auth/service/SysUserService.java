package com.htkeystone.auth.service;

import com.htkeystone.auth.domain.SysDeptEntity;
import com.htkeystone.auth.domain.SysRoleEntity;
import com.htkeystone.auth.domain.SysUserEntity;
import com.htkeystone.auth.dto.system.UserSaveRequest;
import com.htkeystone.auth.dto.system.UserVO;
import com.htkeystone.auth.mapper.SysDeptMapper;
import com.htkeystone.auth.mapper.SysRoleMapper;
import com.htkeystone.auth.mapper.SysUserDeptMapper;
import com.htkeystone.auth.mapper.SysUserMapper;
import com.htkeystone.auth.mapper.SysUserRoleMapper;
import com.htkeystone.auth.security.AuthUserContext;
import com.htkeystone.common.exception.BusinessException;
import com.htkeystone.common.web.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统用户管理。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class SysUserService {

    private static final short STATUS_NORMAL = 1;

    private final SystemAccessService systemAccessService;
    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysUserDeptMapper sysUserDeptMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysDeptMapper sysDeptMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PageResult<UserVO> listUsers(String username, String nickname, Short status, int page, int size) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        long total = sysUserMapper.countByQuery(tenantId, username, nickname, status);
        List<SysUserEntity> rows = total == 0
                ? List.of()
                : sysUserMapper.selectPage(tenantId, username, nickname, status, page * size, size);
        Map<Long, String> roleNameMap = sysRoleMapper.selectAll(tenantId).stream()
                .collect(Collectors.toMap(SysRoleEntity::getId, SysRoleEntity::getRoleName));
        Map<Long, String> deptNameMap = sysDeptMapper.selectAll(tenantId).stream()
                .collect(Collectors.toMap(SysDeptEntity::getId, SysDeptEntity::getDeptName));

        List<UserVO> items = rows.stream()
                .map(user -> toUserVO(user, roleNameMap, deptNameMap))
                .toList();
        return PageResult.<UserVO>builder().items(items).total(total).page(page).size(size).build();
    }

    @Transactional(readOnly = true)
    public UserVO getUser(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        SysUserEntity user = requireUser(id, systemAccessService.tenantId(ctx));
        return toUserVO(user, roleMap(ctx), deptMap(ctx));
    }

    @Transactional
    public UserVO createUser(UserSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BusinessException(400, "密码不能为空");
        }
        if (sysUserMapper.selectByUsername(tenantId, request.getUsername()) != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        SysUserEntity entity = new SysUserEntity();
        entity.setTenantId(tenantId);
        entity.setUsername(request.getUsername());
        entity.setPassword(passwordEncoder.encode(request.getPassword()));
        entity.setNickname(defaultStr(request.getNickname(), request.getUsername()));
        entity.setEmail(request.getEmail());
        entity.setPhone(request.getPhone());
        entity.setGender(request.getGender() == null ? 0 : request.getGender());
        entity.setStatus(request.getStatus() == null ? STATUS_NORMAL : request.getStatus());
        entity.setRemark(request.getRemark());
        sysUserMapper.insert(entity);

        saveRelations(entity.getId(), request.getRoleIds(), request.getDeptIds());
        return toUserVO(requireUser(entity.getId(), tenantId), roleMap(ctx), deptMap(ctx));
    }

    @Transactional
    public UserVO updateUser(Long id, UserSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        SysUserEntity user = requireUser(id, tenantId);

        user.setNickname(defaultStr(request.getNickname(), user.getUsername()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        user.setRemark(request.getRemark());
        sysUserMapper.update(user);

        if (StringUtils.hasText(request.getPassword())) {
            sysUserMapper.updatePassword(id, passwordEncoder.encode(request.getPassword()));
        }

        saveRelations(id, request.getRoleIds(), request.getDeptIds());
        return toUserVO(requireUser(id, tenantId), roleMap(ctx), deptMap(ctx));
    }

    @Transactional
    public void deleteUser(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        if (id.equals(ctx.getUserId())) {
            throw new BusinessException(400, "不能删除当前登录用户");
        }
        requireUser(id, tenantId);
        sysUserRoleMapper.deleteByUserId(id);
        sysUserDeptMapper.deleteByUserId(id);
        sysUserMapper.deleteById(id, tenantId);
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        systemAccessService.requireAdmin();
        AuthUserContext ctx = AuthUserContext.get();
        String tenantId = systemAccessService.tenantId(ctx);
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BusinessException(400, "密码至少 6 位");
        }
        requireUser(id, tenantId);
        sysUserMapper.updatePassword(id, passwordEncoder.encode(newPassword));
    }

    private void saveRelations(Long userId, List<Long> roleIds, List<Long> deptIds) {
        sysUserRoleMapper.deleteByUserId(userId);
        if (roleIds != null && !roleIds.isEmpty()) {
            sysUserRoleMapper.batchInsert(userId, roleIds);
        }
        sysUserDeptMapper.deleteByUserId(userId);
        if (deptIds != null && !deptIds.isEmpty()) {
            sysUserDeptMapper.batchInsert(userId, deptIds);
        }
    }

    private SysUserEntity requireUser(Long id, String tenantId) {
        SysUserEntity user = sysUserMapper.selectById(id, tenantId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    private Map<Long, String> roleMap(AuthUserContext ctx) {
        return sysRoleMapper.selectAll(systemAccessService.tenantId(ctx)).stream()
                .collect(Collectors.toMap(SysRoleEntity::getId, SysRoleEntity::getRoleName));
    }

    private Map<Long, String> deptMap(AuthUserContext ctx) {
        return sysDeptMapper.selectAll(systemAccessService.tenantId(ctx)).stream()
                .collect(Collectors.toMap(SysDeptEntity::getId, SysDeptEntity::getDeptName));
    }

    private UserVO toUserVO(SysUserEntity user, Map<Long, String> roleNameMap, Map<Long, String> deptNameMap) {
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(user.getId());
        List<Long> deptIds = sysUserDeptMapper.selectDeptIdsByUserId(user.getId());
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .gender(user.getGender())
                .status(user.getStatus())
                .roleIds(roleIds)
                .roleNames(roleIds.stream().map(id -> roleNameMap.getOrDefault(id, String.valueOf(id))).toList())
                .deptIds(deptIds)
                .deptNames(deptIds.stream().map(id -> deptNameMap.getOrDefault(id, String.valueOf(id))).toList())
                .createdAt(user.getCreatedAt())
                .remark(user.getRemark())
                .build();
    }

    private String defaultStr(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
