package com.htkeystone.auth.controller;

import com.htkeystone.auth.dto.system.RoleSaveRequest;
import com.htkeystone.auth.dto.system.RoleVO;
import com.htkeystone.auth.service.SysRoleService;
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
 * 系统角色管理 API。
 *
 * @author Xiaohu
 */
@Tag(name = "系统管理-角色", description = "角色 CRUD 与菜单授权")
@RestController
@RequestMapping("/api/v1/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "角色列表")
    @GetMapping
    public ApiResponse<List<RoleVO>> list() {
        return ApiResponse.ok(sysRoleService.listRoles());
    }

    @Operation(summary = "角色详情")
    @GetMapping("/{id}")
    public ApiResponse<RoleVO> get(@PathVariable Long id) {
        return ApiResponse.ok(sysRoleService.getRole(id));
    }

    @Operation(summary = "创建角色")
    @PostMapping
    public ApiResponse<RoleVO> create(@Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.ok(sysRoleService.createRole(request));
    }

    @Operation(summary = "更新角色")
    @PutMapping("/{id}")
    public ApiResponse<RoleVO> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest request) {
        return ApiResponse.ok(sysRoleService.updateRole(id, request));
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return ApiResponse.ok(null);
    }
}
