/**
 * @author Xiaohu
 */

package com.htkeystone.integration.controller;

import com.htkeystone.common.web.ApiResponse;
import com.htkeystone.integration.adapter.LegacySystemAdapter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 外部遗留系统桥接控制器。
 * <p>
 * 为 Python Tool 层和外部系统提供统一的 REST 桥接端点，
 * 所有请求经由 {@link LegacySystemAdapter} 转发至催收业务遗留系统。
 * <p>
 * 端点统一使用 {@code /open/api/legacy/} 前缀，响应体由 {@link ApiResponse} 包装，
 * 请求/响应体均采用 {@code Map<String, Object>} 灵活适配外部系统结构。
 * <p>
 * Knife4j 文档地址：{@code http://{host}:8091/doc.html}
 *
 * @author Xiaohu
 */
@Tag(name = "外部系统桥接", description = "催收遗留系统 REST 桥接端点，供 Python Tool 和外部系统调用")
@Slf4j
@RestController
@RequestMapping("/open/api/legacy")
@RequiredArgsConstructor
public class LegacySystemController {

    private final LegacySystemAdapter legacySystemAdapter;

    /**
     * 校验案件 ID 格式（仅允许字母、数字、连字符、下划线）。
     * <p>
     * 防止路径穿越攻击，确保 caseId 不包含非法字符。
     *
     * @param caseId 案件唯一标识
     * @return 校验失败时返回错误 ApiResponse，校验通过返回 null
     */
    private <T> ApiResponse<T> validateCaseId(String caseId) {
        if (caseId == null || !caseId.matches("^[a-zA-Z0-9\\-_]+$")) {
            return ApiResponse.fail(400, "案件 ID 格式非法");
        }
        return null;
    }

    // ========================= 案件相关 =========================

    /**
     * 查询案件详情。
     * <p>
     * 根据案件 ID 从遗留系统获取完整的案件信息，包括债务人、欠款金额、产品等。
     *
     * @param caseId 案件唯一标识
     * @return 包含案件详情的响应体，data 为 Map 结构
     */
    @Operation(summary = "查询案件详情", description = "根据案件 ID 获取债务人、欠款金额、产品等完整信息")
    @GetMapping("/cases/{caseId}/details")
    public ApiResponse<Map<String, Object>> getCaseDetails(
            @Parameter(description = "案件唯一标识", required = true)
            @PathVariable String caseId) {
        ApiResponse<Map<String, Object>> validationError = validateCaseId(caseId);
        if (validationError != null) return validationError;
        log.info("[LegacyBridge] 查询案件详情，caseId={}", caseId);
        Map<String, Object> result = legacySystemAdapter.get(
                "/cases/" + caseId + "/details", Map.class);
        return wrapResult(result, "查询案件详情");
    }

    /**
     * 更新案件状态。
     * <p>
     * 将案件状态变更为指定值（如：跟进中、已承诺还款、已转法务等），
     * 同时可附带状态变更原因备注。
     *
     * @param caseId 案件唯一标识
     * @param body   请求体，包含 targetStatus（目标状态）和 remark（备注）
     * @return 更新结果响应体
     */
    @Operation(summary = "更新案件状态", description = "变更案件状态（如跟进中、已承诺还款、已转法务等）")
    @PostMapping("/cases/{caseId}/status")
    public ApiResponse<Map<String, Object>> updateCaseStatus(
            @Parameter(description = "案件唯一标识", required = true)
            @PathVariable String caseId,
            @RequestBody Map<String, Object> body) {
        ApiResponse<Map<String, Object>> validationError = validateCaseId(caseId);
        if (validationError != null) return validationError;
        log.info("[LegacyBridge] 更新案件状态，caseId={}，body={}", caseId, body);
        Map<String, Object> result = legacySystemAdapter.post(
                "/cases/" + caseId + "/status", body, Map.class);
        return wrapResult(result, "更新案件状态");
    }

    /**
     * 查询催收员分配信息。
     * <p>
     * 获取当前案件分配的催收员信息，包括催收员 ID、姓名、所属团队等。
     *
     * @param caseId 案件唯一标识
     * @return 包含催收员分配信息的响应体
     */
    @Operation(summary = "查询催收员分配", description = "获取案件当前分配的催收员信息")
    @GetMapping("/cases/{caseId}/collector")
    public ApiResponse<Map<String, Object>> getCollectorAssignment(
            @Parameter(description = "案件唯一标识", required = true)
            @PathVariable String caseId) {
        ApiResponse<Map<String, Object>> validationError = validateCaseId(caseId);
        if (validationError != null) return validationError;
        log.info("[LegacyBridge] 查询催收员分配，caseId={}", caseId);
        Map<String, Object> result = legacySystemAdapter.get(
                "/cases/" + caseId + "/collector", Map.class);
        return wrapResult(result, "查询催收员分配");
    }

    // ========================= 任务相关 =========================

    /**
     * 创建催收任务。
     * <p>
     * 在遗留系统中创建新的催收任务，任务类型可包括：电话催收、短信催收、上门催收等。
     *
     * @param body 请求体，包含 caseId（案件ID）、taskType（任务类型）、assigneeId（执行人ID）、
     *             dueTime（截止时间）等字段
     * @return 创建结果响应体，包含新生成的任务 ID
     */
    @Operation(summary = "创建催收任务", description = "在遗留系统中创建电话/短信/上门等催收任务")
    @PostMapping("/tasks")
    public ApiResponse<Map<String, Object>> createCollectionTask(
            @RequestBody Map<String, Object> body) {
        log.info("[LegacyBridge] 创建催收任务，body={}", body);
        Map<String, Object> result = legacySystemAdapter.post("/tasks", body, Map.class);
        return wrapResult(result, "创建催收任务");
    }

    // ========================= 还款相关 =========================

    /**
     * 查询还款计划。
     * <p>
     * 获取案件关联的还款计划详情，包括期数、每期应还金额、还款日期、已还金额等。
     *
     * @param caseId 案件唯一标识
     * @return 包含还款计划信息的响应体
     */
    @Operation(summary = "查询还款计划", description = "获取案件关联的分期还款计划，含期数、金额、日期等")
    @GetMapping("/cases/{caseId}/repayment-plan")
    public ApiResponse<Map<String, Object>> getRepaymentPlan(
            @Parameter(description = "案件唯一标识", required = true)
            @PathVariable String caseId) {
        ApiResponse<Map<String, Object>> validationError = validateCaseId(caseId);
        if (validationError != null) return validationError;
        log.info("[LegacyBridge] 查询还款计划，caseId={}", caseId);
        Map<String, Object> result = legacySystemAdapter.get(
                "/cases/" + caseId + "/repayment-plan", Map.class);
        return wrapResult(result, "查询还款计划");
    }

    // ========================= 通话记录相关 =========================

    /**
     * 记录通话摘要。
     * <p>
     * 将 AI 智能体生成的通话摘要（含意图识别结果、承诺还款信息等）回写至遗留系统，
     * 作为案件跟进记录留存。
     *
     * @param caseId 案件唯一标识
     * @param body   请求体，包含 callId（通话ID）、summary（摘要内容）、
     *               intent（意图识别结果）、promiseRepay（是否承诺还款）等字段
     * @return 记录结果响应体
     */
    @Operation(summary = "记录通话摘要", description = "将 AI 生成的通话摘要和意图识别结果回写至遗留系统")
    @PostMapping("/cases/{caseId}/call-summary")
    public ApiResponse<Map<String, Object>> logCallSummary(
            @Parameter(description = "案件唯一标识", required = true)
            @PathVariable String caseId,
            @RequestBody Map<String, Object> body) {
        ApiResponse<Map<String, Object>> validationError = validateCaseId(caseId);
        if (validationError != null) return validationError;
        log.info("[LegacyBridge] 记录通话摘要，caseId={}，body={}", caseId, body);
        Map<String, Object> result = legacySystemAdapter.post(
                "/cases/" + caseId + "/call-summary", body, Map.class);
        return wrapResult(result, "记录通话摘要");
    }

    // ========================= 内部工具方法 =========================

    /**
     * 统一包装适配器返回结果。
     * <p>
     * 当适配器返回 null（表示请求失败）时，返回失败响应；否则返回成功响应。
     *
     * @param result      适配器返回的结果 Map
     * @param actionName  操作名称，用于失败时的日志提示
     * @return 包装后的 ApiResponse
     */
    private ApiResponse<Map<String, Object>> wrapResult(Map<String, Object> result, String actionName) {
        if (result == null) {
            // 适配器请求失败（重试耗尽），返回 500 错误码
            log.error("[LegacyBridge] {} 失败：外部系统无响应", actionName);
            return ApiResponse.fail(500, actionName + "失败：外部系统无响应");
        }
        return ApiResponse.ok(result);
    }
}
