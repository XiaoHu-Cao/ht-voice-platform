package com.htkeystone.auth.controller;

import com.htkeystone.auth.dto.system.MenuManageVO;
import com.htkeystone.auth.dto.system.MenuSaveRequest;
import com.htkeystone.auth.service.SysMenuService;
import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 系统菜单管理 API。
 *
 * @author Xiaohu
 */
@Tag(name = "系统管理-菜单", description = "菜单树 CRUD")
@RestController
@RequestMapping("/api/v1/system/menus")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService sysMenuService;

    @Operation(summary = "菜单树")
    @GetMapping
    public ApiResponse<List<MenuManageVO>> tree() {
        return ApiResponse.ok(sysMenuService.listMenuTree());
    }

    @Operation(summary = "菜单详情")
    @GetMapping("/{id}")
    public ApiResponse<MenuManageVO> get(@PathVariable Long id) {
        return ApiResponse.ok(sysMenuService.getMenu(id));
    }

    @Operation(summary = "创建菜单")
    @PostMapping
    public ApiResponse<MenuManageVO> create(@Valid @RequestBody MenuSaveRequest request) {
        return ApiResponse.ok(sysMenuService.createMenu(request));
    }

    @Operation(summary = "更新菜单")
    @PutMapping("/{id}")
    public ApiResponse<MenuManageVO> update(@PathVariable Long id, @Valid @RequestBody MenuSaveRequest request) {
        return ApiResponse.ok(sysMenuService.updateMenu(id, request));
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysMenuService.deleteMenu(id);
        return ApiResponse.ok(null);
    }
}
