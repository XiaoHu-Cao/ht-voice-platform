package com.htkeystone.auth.controller;

import com.htkeystone.auth.dto.system.ResetPasswordRequest;
import com.htkeystone.auth.dto.system.UserSaveRequest;
import com.htkeystone.auth.dto.system.UserVO;
import com.htkeystone.auth.service.SysUserService;
import com.htkeystone.common.web.ApiResponse;
import com.htkeystone.common.web.PageResult;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统用户管理 API。
 *
 * @author Xiaohu
 */
@Tag(name = "系统管理-用户", description = "用户 CRUD")
@RestController
@RequestMapping("/api/v1/system/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @Operation(summary = "分页查询用户")
    @GetMapping
    public ApiResponse<PageResult<UserVO>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Short status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(sysUserService.listUsers(username, nickname, status, page, size));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    public ApiResponse<UserVO> get(@PathVariable Long id) {
        return ApiResponse.ok(sysUserService.getUser(id));
    }

    @Operation(summary = "创建用户")
    @PostMapping
    public ApiResponse<UserVO> create(@Valid @RequestBody UserSaveRequest request) {
        return ApiResponse.ok(sysUserService.createUser(request));
    }

    @Operation(summary = "更新用户")
    @PutMapping("/{id}")
    public ApiResponse<UserVO> update(@PathVariable Long id, @Valid @RequestBody UserSaveRequest request) {
        return ApiResponse.ok(sysUserService.updateUser(id, request));
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return ApiResponse.ok(null);
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest request) {
        sysUserService.resetPassword(id, request.getPassword());
        return ApiResponse.ok(null);
    }
}
