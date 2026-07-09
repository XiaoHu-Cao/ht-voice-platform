package com.htkeystone.agentmgmt.controller;

import com.htkeystone.agentmgmt.dto.flow.CompiledFlowVO;
import com.htkeystone.agentmgmt.dto.flow.FlowDefinitionVO;
import com.htkeystone.agentmgmt.dto.flow.FlowSaveRequest;
import com.htkeystone.agentmgmt.dto.flow.FlowToolVO;
import com.htkeystone.agentmgmt.dto.flow.FlowValidationResultVO;
import com.htkeystone.agentmgmt.service.FlowDefinitionService;
import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 业务智能体流程设计 REST API（P0）。
 *
 * @author Xiaohu
 */
@Tag(name = "业务智能体流程", description = "流程设计 DSL 保存、校验、编译发布")
@RestController
@RequiredArgsConstructor
public class AgentFlowController {

    private static final String DEFAULT_TENANT = "default";

    private final FlowDefinitionService flowDefinitionService;

    @Operation(summary = "Tool 节点目录", description = "流程设计器节点库数据源")
    @GetMapping("/api/v1/flows/tools")
    public ApiResponse<List<FlowToolVO>> listTools() {
        return ApiResponse.ok(flowDefinitionService.listTools());
    }

    @Operation(summary = "失联修复流程模板", description = "P0 默认模板，可一键导入设计器")
    @GetMapping("/api/v1/flows/templates/lost-contact-repair")
    public ApiResponse<Map<String, Object>> lostContactRepairTemplate() {
        return ApiResponse.ok(flowDefinitionService.getLostContactRepairTemplate());
    }

    @Operation(summary = "获取智能体流程设计")
    @GetMapping("/api/v1/agents/{id}/flow")
    public ApiResponse<FlowDefinitionVO> getFlow(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @PathVariable("id") String agentId) {
        return ApiResponse.ok(flowDefinitionService.getFlow(resolveTenant(tenantId), agentId));
    }

    @Operation(summary = "保存流程设计草稿", description = "校验通过后写入 flow_def，状态置 DRAFT")
    @PutMapping("/api/v1/agents/{id}/flow")
    public ApiResponse<FlowDefinitionVO> saveFlow(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @PathVariable("id") String agentId,
            @Valid @RequestBody FlowSaveRequest request) {
        return ApiResponse.ok(flowDefinitionService.saveFlow(resolveTenant(tenantId), agentId, request));
    }

    @Operation(summary = "校验流程设计")
    @PostMapping("/api/v1/agents/{id}/flow/validate")
    public ApiResponse<FlowValidationResultVO> validateFlow(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @PathVariable("id") String agentId,
            @RequestBody(required = false) FlowSaveRequest request) {
        Map<String, Object> def = request != null ? request.getFlowDefinition() : null;
        return ApiResponse.ok(flowDefinitionService.validateFlow(resolveTenant(tenantId), agentId, def));
    }

    @Operation(summary = "发布流程", description = "编译写入 compiled_flow，智能体置 ACTIVE")
    @PostMapping("/api/v1/agents/{id}/flow/publish")
    public ApiResponse<CompiledFlowVO> publishFlow(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @PathVariable("id") String agentId) {
        return ApiResponse.ok(flowDefinitionService.publishFlow(resolveTenant(tenantId), agentId));
    }

    @Operation(summary = "获取编译产物", description = "供 biz-agent-runtime 加载")
    @GetMapping("/api/v1/agents/{id}/flow/compiled")
    public ApiResponse<CompiledFlowVO> getCompiledFlow(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @PathVariable("id") String agentId) {
        return ApiResponse.ok(flowDefinitionService.getCompiledFlow(resolveTenant(tenantId), agentId));
    }

    private String resolveTenant(String tenantId) {
        return (tenantId == null || tenantId.isBlank()) ? DEFAULT_TENANT : tenantId;
    }
}
