package com.htkeystone.agentmgmt.controller;

import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import com.htkeystone.agentmgmt.dto.AgentCreateRequest;
import com.htkeystone.agentmgmt.dto.AgentUpdateRequest;
import com.htkeystone.agentmgmt.dto.AgentVO;
import com.htkeystone.agentmgmt.service.AgentService;
import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.web.ApiResponse;
import com.htkeystone.common.web.PageResult;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 智能体配置 REST API。
 * <p>
 * 供管理后台 CRUD 及 Python Agent 运行时按 ID 加载配置。
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Tag(name = "智能体配置", description = "Agent CRUD，支持 OpenAPI 3 导出")
@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
public class AgentController {

    private static final String DEFAULT_TENANT = "default";

    private final AgentService agentService;

    @Operation(summary = "分页查询智能体", description = "按租户、类型、状态、名称筛选；默认排除 DEPRECATED")
    @GetMapping
    public ApiResponse<PageResult<AgentVO>> listAgents(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "智能体类型") @RequestParam(required = false) AgentType type,
            @Parameter(description = "状态") @RequestParam(required = false) AgentStatus status,
            @Parameter(description = "名称模糊搜索") @RequestParam(required = false) String name,
            @Parameter(description = "是否包含已废弃") @RequestParam(defaultValue = "false") boolean includeDeprecated,
            @Parameter(description = "页码，从 0 开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {
        String resolvedTenant = resolveTenant(tenantId);
        PageResult<AgentVO> result = agentService.listAgents(
                resolvedTenant, type, status, name, includeDeprecated, page, size);
        return ApiResponse.ok(result);
    }

    @Operation(summary = "查询智能体详情")
    @GetMapping("/{id}")
    public ApiResponse<AgentVO> getAgent(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "智能体 ID", required = true) @PathVariable String id) {
        return ApiResponse.ok(agentService.getAgent(resolveTenant(tenantId), id));
    }

    @Operation(summary = "创建智能体", description = "初始 version=1，默认状态 DRAFT")
    @PostMapping
    public ApiResponse<AgentVO> createAgent(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Valid @RequestBody AgentCreateRequest request) {
        return ApiResponse.ok(agentService.createAgent(resolveTenant(tenantId), request));
    }

    @Operation(summary = "更新智能体", description = "配置变更后 version 自动 +1")
    @PutMapping("/{id}")
    public ApiResponse<AgentVO> updateAgent(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "智能体 ID", required = true) @PathVariable String id,
            @Valid @RequestBody AgentUpdateRequest request) {
        return ApiResponse.ok(agentService.updateAgent(resolveTenant(tenantId), id, request));
    }

    @Operation(summary = "废弃智能体", description = "软删除：status 置为 DEPRECATED")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAgent(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "智能体 ID", required = true) @PathVariable String id) {
        agentService.deleteAgent(resolveTenant(tenantId), id);
        return ApiResponse.ok(null);
    }

    private String resolveTenant(String tenantId) {
        return (tenantId == null || tenantId.isBlank()) ? DEFAULT_TENANT : tenantId;
    }
}
