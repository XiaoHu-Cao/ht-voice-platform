package com.htkeystone.agentmgmt.controller;

import com.htkeystone.agentmgmt.dto.AgentGroupCreateRequest;
import com.htkeystone.agentmgmt.dto.AgentGroupVO;
import com.htkeystone.agentmgmt.service.AgentGroupService;
import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 智能体分组 REST API。
 * <p>
 * 供管理后台对智能体分组进行 CRUD 操作。
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Tag(name = "智能体分组", description = "Agent Group CRUD")
@RestController
@RequestMapping("/api/v1/agent-groups")
@RequiredArgsConstructor
public class AgentGroupController {

    private static final String DEFAULT_TENANT = "default";

    private final AgentGroupService agentGroupService;

    @Operation(summary = "查询租户下所有分组", description = "按 sort_order 升序返回")
    @GetMapping
    public ApiResponse<List<AgentGroupVO>> listGroups(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId) {
        List<AgentGroupVO> groups = agentGroupService.listGroups(resolveTenant(tenantId));
        return ApiResponse.ok(groups);
    }

    @Operation(summary = "查询单个分组详情")
    @GetMapping("/{id}")
    public ApiResponse<AgentGroupVO> getGroup(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "分组 ID", required = true) @PathVariable String id) {
        return ApiResponse.ok(agentGroupService.getGroup(resolveTenant(tenantId), id));
    }

    @Operation(summary = "创建新分组")
    @PostMapping
    public ApiResponse<AgentGroupVO> createGroup(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Valid @RequestBody AgentGroupCreateRequest request) {
        return ApiResponse.ok(agentGroupService.createGroup(resolveTenant(tenantId), request));
    }

    @Operation(summary = "更新分组名称与排序")
    @PutMapping("/{id}")
    public ApiResponse<AgentGroupVO> updateGroup(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "分组 ID", required = true) @PathVariable String id,
            @Valid @RequestBody AgentGroupCreateRequest request) {
        return ApiResponse.ok(agentGroupService.updateGroup(resolveTenant(tenantId), id, request));
    }

    @Operation(summary = "删除分组", description = "默认分组不可删除")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteGroup(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "分组 ID", required = true) @PathVariable String id) {
        agentGroupService.deleteGroup(resolveTenant(tenantId), id);
        return ApiResponse.ok(null);
    }

    private String resolveTenant(String tenantId) {
        return (tenantId == null || tenantId.isBlank()) ? DEFAULT_TENANT : tenantId;
    }
}
