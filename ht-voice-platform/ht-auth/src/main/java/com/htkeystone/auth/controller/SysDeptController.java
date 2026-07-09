package com.htkeystone.auth.controller;

import com.htkeystone.auth.dto.system.DeptSaveRequest;
import com.htkeystone.auth.dto.system.DeptVO;
import com.htkeystone.auth.service.SysDeptService;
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
 * 系统部门管理 API。
 *
 * @author Xiaohu
 */
@Tag(name = "系统管理-部门", description = "部门树 CRUD")
@RestController
@RequestMapping("/api/v1/system/depts")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;

    @Operation(summary = "部门树")
    @GetMapping
    public ApiResponse<List<DeptVO>> tree() {
        return ApiResponse.ok(sysDeptService.listDeptTree());
    }

    @Operation(summary = "部门详情")
    @GetMapping("/{id}")
    public ApiResponse<DeptVO> get(@PathVariable Long id) {
        return ApiResponse.ok(sysDeptService.getDept(id));
    }

    @Operation(summary = "创建部门")
    @PostMapping
    public ApiResponse<DeptVO> create(@Valid @RequestBody DeptSaveRequest request) {
        return ApiResponse.ok(sysDeptService.createDept(request));
    }

    @Operation(summary = "更新部门")
    @PutMapping("/{id}")
    public ApiResponse<DeptVO> update(@PathVariable Long id, @Valid @RequestBody DeptSaveRequest request) {
        return ApiResponse.ok(sysDeptService.updateDept(id, request));
    }

    @Operation(summary = "删除部门")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysDeptService.deleteDept(id);
        return ApiResponse.ok(null);
    }
}
