package com.htkeystone.auth.service;

import com.htkeystone.auth.domain.SysDeptEntity;
import com.htkeystone.auth.dto.system.DeptSaveRequest;
import com.htkeystone.auth.dto.system.DeptVO;
import com.htkeystone.auth.mapper.SysDeptMapper;
import com.htkeystone.auth.mapper.SysUserDeptMapper;
import com.htkeystone.auth.security.AuthUserContext;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统部门管理。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class SysDeptService {

    private static final short STATUS_NORMAL = 1;

    private final SystemAccessService systemAccessService;
    private final SysDeptMapper sysDeptMapper;
    private final SysUserDeptMapper sysUserDeptMapper;

    @Transactional(readOnly = true)
    public List<DeptVO> listDeptTree() {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        return buildTree(sysDeptMapper.selectAll(systemAccessService.tenantId(ctx)));
    }

    @Transactional(readOnly = true)
    public DeptVO getDept(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        return toVO(requireDept(id, systemAccessService.tenantId(ctx)), List.of());
    }

    @Transactional
    public DeptVO createDept(DeptSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        Long parentId = request.getParentId() == null ? 0L : request.getParentId();
        String ancestors = buildAncestors(parentId, tenantId);

        SysDeptEntity entity = new SysDeptEntity();
        entity.setTenantId(tenantId);
        entity.setParentId(parentId);
        entity.setAncestors(ancestors);
        applyRequest(entity, request);
        sysDeptMapper.insert(entity);
        return toVO(requireDept(entity.getId(), tenantId), List.of());
    }

    @Transactional
    public DeptVO updateDept(Long id, DeptSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        SysDeptEntity dept = requireDept(id, tenantId);
        Long parentId = request.getParentId() == null ? dept.getParentId() : request.getParentId();
        if (parentId.equals(id)) {
            throw new BusinessException(400, "上级部门不能选择自己");
        }
        dept.setParentId(parentId);
        dept.setAncestors(buildAncestors(parentId, tenantId));
        applyRequest(dept, request);
        sysDeptMapper.update(dept);
        return toVO(requireDept(id, tenantId), List.of());
    }

    @Transactional
    public void deleteDept(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        requireDept(id, tenantId);
        if (id == 1L) {
            throw new BusinessException(400, "根部门不可删除");
        }
        if (sysDeptMapper.countChildren(id, tenantId) > 0) {
            throw new BusinessException(400, "存在子部门，无法删除");
        }
        if (sysUserDeptMapper.countByDeptId(id) > 0) {
            throw new BusinessException(400, "部门下存在用户，无法删除");
        }
        sysDeptMapper.deleteById(id, tenantId);
    }

    private String buildAncestors(Long parentId, String tenantId) {
        if (parentId == null || parentId == 0L) {
            return "0";
        }
        SysDeptEntity parent = requireDept(parentId, tenantId);
        return parent.getAncestors() + "," + parentId;
    }

    private SysDeptEntity requireDept(Long id, String tenantId) {
        SysDeptEntity dept = sysDeptMapper.selectById(id, tenantId);
        if (dept == null) {
            throw new BusinessException(404, "部门不存在");
        }
        return dept;
    }

    private void applyRequest(SysDeptEntity entity, DeptSaveRequest request) {
        entity.setDeptName(request.getDeptName());
        entity.setDeptCode(request.getDeptCode());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setLeader(request.getLeader());
        entity.setPhone(request.getPhone());
        entity.setEmail(request.getEmail());
        entity.setStatus(request.getStatus() == null ? STATUS_NORMAL : request.getStatus());
        entity.setRemark(request.getRemark());
    }

    private List<DeptVO> buildTree(List<SysDeptEntity> depts) {
        Map<Long, DeptVO> nodeMap = new LinkedHashMap<>();
        for (SysDeptEntity dept : depts) {
            nodeMap.put(dept.getId(), toVO(dept, new ArrayList<>()));
        }
        List<DeptVO> roots = new ArrayList<>();
        for (SysDeptEntity dept : depts) {
            DeptVO node = nodeMap.get(dept.getId());
            if (dept.getParentId() == null || dept.getParentId() == 0L || !nodeMap.containsKey(dept.getParentId())) {
                roots.add(node);
            } else {
                nodeMap.get(dept.getParentId()).getChildren().add(node);
            }
        }
        sortTree(roots);
        return roots;
    }

    private void sortTree(List<DeptVO> nodes) {
        nodes.sort(Comparator.comparing(DeptVO::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(DeptVO::getId));
        for (DeptVO node : nodes) {
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                sortTree(node.getChildren());
            }
        }
    }

    private DeptVO toVO(SysDeptEntity dept, List<DeptVO> children) {
        return DeptVO.builder()
                .id(dept.getId())
                .parentId(dept.getParentId())
                .deptName(dept.getDeptName())
                .deptCode(dept.getDeptCode())
                .sortOrder(dept.getSortOrder())
                .leader(dept.getLeader())
                .phone(dept.getPhone())
                .email(dept.getEmail())
                .status(dept.getStatus())
                .remark(dept.getRemark())
                .children(children)
                .build();
    }
}
