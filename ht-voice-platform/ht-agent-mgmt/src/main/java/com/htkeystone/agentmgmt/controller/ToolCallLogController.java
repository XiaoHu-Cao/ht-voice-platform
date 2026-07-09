package com.htkeystone.agentmgmt.controller;

import com.htkeystone.agentmgmt.dto.ToolCallSuccessRateVO;
import com.htkeystone.agentmgmt.service.ToolCallLogService;
import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.entity.ToolCallLog;
import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Tool 调用日志 REST API。
 * <p>
 * 提供日志写入（供 Python Agent 上报）及多维度查询能力：
 * <ul>
 *   <li>按 traceId 查询完整调用链</li>
 *   <li>按 agentId 查询最近调用记录</li>
 *   <li>按 toolName 统计成功率</li>
 * </ul>
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Slf4j
@Tag(name = "Tool 调用日志", description = "Agent Tool 执行日志上报与查询")
@RestController
@RequestMapping("/api/v1/agent-mgmt/tool-call-logs")
@RequiredArgsConstructor
public class ToolCallLogController {

    private final ToolCallLogService toolCallLogService;

    /**
     * 保存 Tool 调用日志。
     * <p>
     * 由 Python tool-hub 在 Tool 执行完成后异步调用，将日志写入数据库。
     * 请求体中 JSONB 字段（requestParams、responseData）以字符串形式传入。
     *
     * @param logEntity 调用日志实体（不含 id，createdAt 由数据库生成）
     * @return 操作结果
     */
    @Operation(summary = "保存 Tool 调用日志", description = "Python Agent 执行 Tool 后异步上报日志")
    @PostMapping
    public ApiResponse<Void> saveLog(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @RequestBody ToolCallLog logEntity) {
        // 若请求头携带租户 ID，则覆盖实体中的 tenantId（以 Header 为准）
        if (tenantId != null && !tenantId.isBlank()) {
            logEntity.setTenantId(tenantId);
        }
        toolCallLogService.saveLog(logEntity);
        return ApiResponse.ok(null);
    }

    /**
     * 按全链路追踪 ID 查询调用链日志。
     * <p>
     * 结果按创建时间升序排列，可还原 Tool 调用的完整执行链路。
     *
     * @param traceId 追踪 ID
     * @return 调用链日志列表
     */
    @Operation(summary = "按追踪 ID 查询调用链", description = "按 traceId 查询完整 Tool 调用链路，按时间升序")
    @GetMapping("/trace/{traceId}")
    public ApiResponse<List<ToolCallLog>> getByTraceId(
            @Parameter(description = "全链路追踪 ID", required = true) @PathVariable String traceId) {
        List<ToolCallLog> logs = toolCallLogService.getByTraceId(traceId);
        return ApiResponse.ok(logs);
    }

    /**
     * 按智能体 ID 查询最近的调用日志。
     * <p>
     * 默认返回最近 50 条，可通过 limit 参数调整上限。
     *
     * @param agentId 智能体 ID
     * @param limit   返回条数上限（可选，默认 50）
     * @return 调用日志列表，按创建时间降序
     */
    @Operation(summary = "按智能体查询最近调用", description = "查询指定 Agent 最近的 Tool 调用记录")
    @GetMapping("/agent/{agentId}")
    public ApiResponse<List<ToolCallLog>> getRecentByAgentId(
            @Parameter(description = "智能体 ID", required = true) @PathVariable String agentId,
            @Parameter(description = "返回条数上限，默认 50") @RequestParam(required = false, defaultValue = "50") Integer limit) {
        List<ToolCallLog> logs = toolCallLogService.getRecentByAgentId(agentId, limit);
        return ApiResponse.ok(logs);
    }

    /**
     * 统计指定 Tool 的成功率。
     * <p>
     * 默认统计最近 7 天，可通过 days 参数调整时间窗口。
     * 返回总调用次数、成功次数及成功率百分比。
     *
     * @param toolName Tool 名称（对应 registry.py 中注册的函数名）
     * @param days     统计天数（可选，默认 7）
     * @return 成功率统计结果
     */
    @Operation(summary = "Tool 成功率统计", description = "统计指定 Tool 在最近 N 天内的调用成功率")
    @GetMapping("/stats/success-rate")
    public ApiResponse<ToolCallSuccessRateVO> getSuccessRate(
            @Parameter(description = "Tool 名称", required = true) @RequestParam String toolName,
            @Parameter(description = "统计天数，默认 7") @RequestParam(required = false, defaultValue = "7") Integer days) {
        ToolCallSuccessRateVO result = toolCallLogService.getSuccessRate(toolName, days);
        return ApiResponse.ok(result);
    }
}
