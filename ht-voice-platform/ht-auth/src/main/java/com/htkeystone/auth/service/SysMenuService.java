package com.htkeystone.auth.service;

import com.htkeystone.auth.domain.SysMenuEntity;
import com.htkeystone.auth.dto.system.MenuManageVO;
import com.htkeystone.auth.dto.system.MenuSaveRequest;
import com.htkeystone.auth.mapper.SysMenuMapper;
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
 * 系统菜单管理。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private static final short STATUS_NORMAL = 1;

    private final SystemAccessService systemAccessService;
    private final SysMenuMapper sysMenuMapper;

    @Transactional(readOnly = true)
    public List<MenuManageVO> listMenuTree() {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        List<SysMenuEntity> menus = sysMenuMapper.selectAll(systemAccessService.tenantId(ctx));
        return buildTree(menus);
    }

    @Transactional(readOnly = true)
    public MenuManageVO getMenu(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        SysMenuEntity menu = requireMenu(id, systemAccessService.tenantId(ctx));
        return toVO(menu, List.of());
    }

    @Transactional
    public MenuManageVO createMenu(MenuSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        validateParent(request.getParentId(), tenantId);

        SysMenuEntity entity = toEntity(request, tenantId);
        entity.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        sysMenuMapper.insert(entity);
        return toVO(requireMenu(entity.getId(), tenantId), List.of());
    }

    @Transactional
    public MenuManageVO updateMenu(Long id, MenuSaveRequest request) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        SysMenuEntity menu = requireMenu(id, tenantId);
        if (request.getParentId() != null && request.getParentId().equals(id)) {
            throw new BusinessException(400, "父菜单不能选择自己");
        }
        validateParent(request.getParentId(), tenantId);

        menu.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        applyRequest(menu, request);
        sysMenuMapper.update(menu);
        return toVO(requireMenu(id, tenantId), List.of());
    }

    @Transactional
    public void deleteMenu(Long id) {
        AuthUserContext ctx = systemAccessService.requireAdmin();
        String tenantId = systemAccessService.tenantId(ctx);
        requireMenu(id, tenantId);
        if (sysMenuMapper.countChildren(id, tenantId) > 0) {
            throw new BusinessException(400, "存在子菜单，无法删除");
        }
        sysMenuMapper.deleteById(id, tenantId);
    }

    private void validateParent(Long parentId, String tenantId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (requireMenu(parentId, tenantId) == null) {
            throw new BusinessException(400, "父菜单不存在");
        }
    }

    private SysMenuEntity requireMenu(Long id, String tenantId) {
        SysMenuEntity menu = sysMenuMapper.selectById(id, tenantId);
        if (menu == null) {
            throw new BusinessException(404, "菜单不存在");
        }
        return menu;
    }

    private SysMenuEntity toEntity(MenuSaveRequest request, String tenantId) {
        SysMenuEntity entity = new SysMenuEntity();
        entity.setTenantId(tenantId);
        applyRequest(entity, request);
        return entity;
    }

    private void applyRequest(SysMenuEntity entity, MenuSaveRequest request) {
        entity.setMenuName(request.getMenuName());
        entity.setMenuType(request.getMenuType());
        entity.setPath(request.getPath());
        entity.setComponent(request.getComponent());
        entity.setPerms(request.getPerms());
        entity.setIcon(request.getIcon());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setVisible(request.getVisible() == null ? 1 : request.getVisible());
        entity.setStatus(request.getStatus() == null ? STATUS_NORMAL : request.getStatus());
        entity.setRemark(request.getRemark());
    }

    private List<MenuManageVO> buildTree(List<SysMenuEntity> menus) {
        Map<Long, MenuManageVO> nodeMap = new LinkedHashMap<>();
        for (SysMenuEntity menu : menus) {
            nodeMap.put(menu.getId(), toVO(menu, new ArrayList<>()));
        }
        List<MenuManageVO> roots = new ArrayList<>();
        for (SysMenuEntity menu : menus) {
            MenuManageVO node = nodeMap.get(menu.getId());
            if (menu.getParentId() == null || menu.getParentId() == 0L || !nodeMap.containsKey(menu.getParentId())) {
                roots.add(node);
            } else {
                nodeMap.get(menu.getParentId()).getChildren().add(node);
            }
        }
        sortTree(roots);
        return roots;
    }

    private void sortTree(List<MenuManageVO> nodes) {
        nodes.sort(Comparator.comparing(MenuManageVO::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(MenuManageVO::getId));
        for (MenuManageVO node : nodes) {
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                sortTree(node.getChildren());
            }
        }
    }

    private MenuManageVO toVO(SysMenuEntity menu, List<MenuManageVO> children) {
        return MenuManageVO.builder()
                .id(menu.getId())
                .parentId(menu.getParentId())
                .menuName(menu.getMenuName())
                .menuType(menu.getMenuType())
                .path(menu.getPath())
                .component(menu.getComponent())
                .perms(menu.getPerms())
                .icon(menu.getIcon())
                .sortOrder(menu.getSortOrder())
                .visible(menu.getVisible())
                .status(menu.getStatus())
                .remark(menu.getRemark())
                .children(children)
                .build();
    }
}
