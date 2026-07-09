package com.htkeystone.compliance.controller;

import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.web.ApiResponse;
import com.htkeystone.common.web.PageResult;
import com.htkeystone.compliance.dto.PreDialCheckRequest;
import com.htkeystone.compliance.dto.PreDialCheckResult;
import com.htkeystone.compliance.entity.Blacklist;
import com.htkeystone.compliance.entity.ComplianceRule;
import com.htkeystone.compliance.service.BlacklistService;
import com.htkeystone.compliance.service.ComplianceRuleService;
import com.htkeystone.compliance.service.ComplianceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

import java.util.List;
import java.util.Map;

/**
 * 合规引擎 REST API。
 * <p>
 * 提供拨号前合规检查、通话中检测及规则/黑名单管理端点：
 * <ul>
 *   <li>拨号前检查：禁呼时段、频次限制、黑名单校验</li>
 *   <li>通话中检测：P1 阶段实现，当前暂返回 passed=true</li>
 *   <li>合规规则 CRUD</li>
 *   <li>黑名单管理</li>
 * </ul>
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Slf4j
@Tag(name = "合规引擎", description = "拨号前合规检查、通话中检测及规则/黑名单管理")
@RestController
@RequestMapping("/api/v1/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService complianceService;
    private final ComplianceRuleService complianceRuleService;
    private final BlacklistService blacklistService;

    // ==================== 合规检查端点 ====================

    /**
     * 拨号前合规检查。
     * <p>
     * 依次检查禁呼时段、呼叫频次、黑名单，任一不通过则拒绝拨号。
     * 由 ht-campaign 或 ht-call-control 在发起呼叫前调用。
     *
     * @param tenantId 租户 ID（请求头，优先级高于请求体）
     * @param request  拨号前检查请求体
     * @return 检查结果（allowed、reason、blockedBy）
     */
    @Operation(summary = "拨号前合规检查", description = "检查禁呼时段、频次限制、黑名单，返回是否允许拨号")
    @PostMapping("/pre-dial/check")
    public ApiResponse<PreDialCheckResult> preDialCheck(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @RequestBody PreDialCheckRequest request) {
        PreDialCheckResult result = complianceService.preDialCheck(request, tenantId);
        return ApiResponse.ok(result);
    }

    /**
     * 通话中合规检测。
     * <p>
     * P1 阶段实现实时语音合规分析（如情绪检测、敏感词识别）。
     * 当前阶段暂返回 passed=true。
     *
     * @param request 通话中检测请求（包含 callId、sessionId 等）
     * @return 检测结果（passed、reason）
     */
    @Operation(summary = "通话中合规检测", description = "P1 阶段实现实时语音合规分析，当前暂返回 passed=true")
    @PostMapping("/in-call/check")
    public ApiResponse<Map<String, Object>> inCallCheck(
            @RequestBody Map<String, Object> request) {
        // P1 阶段实现实时语音合规分析（如情绪检测、敏感词识别）
        // 当前阶段暂返回 passed=true
        return ApiResponse.ok(Map.of(
                "passed", true,
                "reason", ""
        ));
    }

    // ==================== 合规规则管理端点 ====================

    /**
     * 查询合规规则列表。
     * <p>
     * 支持按租户过滤和分页查询。
     *
     * @param tenantId 租户 ID（可选）
     * @param page     页码（从 1 开始，默认 1）
     * @param size     每页条数（默认 20）
     * @return 分页规则列表
     */
    @Operation(summary = "查询合规规则列表", description = "支持按租户过滤和分页查询")
    @GetMapping("/rules")
    public ApiResponse<PageResult<ComplianceRule>> listRules(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "页码，从 1 开始") @RequestParam(required = false, defaultValue = "1") Integer page,
            @Parameter(description = "每页条数") @RequestParam(required = false, defaultValue = "20") Integer size) {
        int effectivePage = (page != null && page > 0) ? page : 1;
        int effectiveSize = (size != null && size > 0) ? size : 20;
        int offset = (effectivePage - 1) * effectiveSize;

        List<ComplianceRule> rules = complianceRuleService.findAll(tenantId, offset, effectiveSize);
        long total = complianceRuleService.countAll(tenantId);

        PageResult<ComplianceRule> result = PageResult.<ComplianceRule>builder()
                .items(rules)
                .total(total)
                .page(effectivePage)
                .size(effectiveSize)
                .build();

        return ApiResponse.ok(result);
    }

    /**
     * 创建合规规则。
     *
     * @param tenantId 租户 ID（请求头）
     * @param rule     规则实体
     * @return 创建后的规则实体（含生成的 ID）
     */
    @Operation(summary = "创建合规规则", description = "创建新的合规规则（禁呼时段、频次限制、黑名单策略等）")
    @PostMapping("/rules")
    public ApiResponse<ComplianceRule> createRule(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @RequestBody ComplianceRule rule) {
        // 若请求头携带租户 ID，则覆盖实体中的 tenantId（以 Header 为准）
        if (tenantId != null && !tenantId.isBlank()) {
            rule.setTenantId(tenantId);
        }
        ComplianceRule saved = complianceRuleService.save(rule);
        return ApiResponse.ok(saved);
    }

    /**
     * 更新合规规则。
     * <p>
     * 校验规则是否属于当前租户，防止跨租户修改。
     *
     * @param tenantId 租户 ID（请求头）
     * @param ruleId   规则 ID
     * @param rule     规则实体（不含 id，id 从路径获取）
     * @return 更新后的规则实体
     */
    @Operation(summary = "更新合规规则", description = "按 ID 更新合规规则配置，校验租户归属")
    @PutMapping("/rules/{ruleId}")
    public ApiResponse<ComplianceRule> updateRule(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "规则 ID", required = true) @PathVariable Long ruleId,
            @RequestBody ComplianceRule rule) {
        // 先查询现有规则
        ComplianceRule existing = complianceRuleService.findById(ruleId);
        if (existing == null) {
            throw new com.htkeystone.common.exception.BusinessException(404, "规则不存在");
        }
        // 验证租户归属：以请求头为准，若请求头为空则使用现有规则的租户 ID
        String effectiveTenantId = (tenantId != null && !tenantId.isBlank()) ? tenantId : existing.getTenantId();
        if (!effectiveTenantId.equals(existing.getTenantId())) {
            throw new com.htkeystone.common.exception.BusinessException(403, "无权修改此规则");
        }
        rule.setId(ruleId);
        rule.setTenantId(effectiveTenantId);
        ComplianceRule updated = complianceRuleService.save(rule);
        return ApiResponse.ok(updated);
    }

    /**
     * 删除合规规则。
     * <p>
     * 校验规则是否属于当前租户，防止跨租户删除。
     *
     * @param tenantId 租户 ID（请求头）
     * @param ruleId   规则 ID
     * @return 操作结果
     */
    @Operation(summary = "删除合规规则", description = "按 ID 删除合规规则，校验租户归属")
    @DeleteMapping("/rules/{ruleId}")
    public ApiResponse<Void> deleteRule(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "规则 ID", required = true) @PathVariable Long ruleId) {
        // 先查询现有规则
        ComplianceRule existing = complianceRuleService.findById(ruleId);
        if (existing == null) {
            throw new com.htkeystone.common.exception.BusinessException(404, "规则不存在");
        }
        // 验证租户归属
        String effectiveTenantId = (tenantId != null && !tenantId.isBlank()) ? tenantId : existing.getTenantId();
        if (!effectiveTenantId.equals(existing.getTenantId())) {
            throw new com.htkeystone.common.exception.BusinessException(403, "无权删除此规则");
        }
        complianceRuleService.deleteById(ruleId);
        return ApiResponse.ok(null);
    }

    // ==================== 黑名单管理端点 ====================

    /**
     * 查询黑名单列表。
     * <p>
     * 支持按租户过滤和分页查询。
     *
     * @param tenantId 租户 ID（请求头）
     * @param page     页码（从 1 开始，默认 1）
     * @param size     每页条数（默认 20）
     * @return 分页黑名单列表
     */
    @Operation(summary = "查询黑名单列表", description = "支持按租户过滤和分页查询")
    @GetMapping("/blacklist")
    public ApiResponse<PageResult<Blacklist>> listBlacklist(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "页码，从 1 开始") @RequestParam(required = false, defaultValue = "1") Integer page,
            @Parameter(description = "每页条数") @RequestParam(required = false, defaultValue = "20") Integer size) {
        int effectivePage = (page != null && page > 0) ? page : 1;
        int effectiveSize = (size != null && size > 0) ? size : 20;
        int offset = (effectivePage - 1) * effectiveSize;

        List<Blacklist> blacklists = blacklistService.findAll(tenantId, offset, effectiveSize);
        long total = blacklistService.countAll(tenantId);

        PageResult<Blacklist> result = PageResult.<Blacklist>builder()
                .items(blacklists)
                .total(total)
                .page(effectivePage)
                .size(effectiveSize)
                .build();

        return ApiResponse.ok(result);
    }

    /**
     * 添加黑名单记录。
     *
     * @param tenantId  租户 ID（请求头）
     * @param blacklist 黑名单实体
     * @return 创建后的黑名单实体（含生成的 ID）
     */
    @Operation(summary = "添加黑名单记录", description = "将指定号码加入黑名单")
    @PostMapping("/blacklist")
    public ApiResponse<Blacklist> addBlacklist(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @RequestBody Blacklist blacklist) {
        // 若请求头携带租户 ID，则覆盖实体中的 tenantId（以 Header 为准）
        if (tenantId != null && !tenantId.isBlank()) {
            blacklist.setTenantId(tenantId);
        }
        Blacklist saved = blacklistService.addBlacklist(blacklist);
        return ApiResponse.ok(saved);
    }

    /**
     * 移除黑名单记录。
     * <p>
     * 校验黑名单是否属于当前租户，防止跨租户删除。
     *
     * @param tenantId 租户 ID（请求头）
     * @param id       黑名单记录 ID
     * @return 操作结果
     */
    @Operation(summary = "移除黑名单记录", description = "按 ID 移除黑名单记录，校验租户归属")
    @DeleteMapping("/blacklist/{id}")
    public ApiResponse<Void> removeBlacklist(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "黑名单记录 ID", required = true) @PathVariable Long id) {
        // 先查询现有记录
        Blacklist existing = blacklistService.findById(id);
        if (existing == null) {
            throw new com.htkeystone.common.exception.BusinessException(404, "黑名单记录不存在");
        }
        // 验证租户归属
        String effectiveTenantId = (tenantId != null && !tenantId.isBlank()) ? tenantId : existing.getTenantId();
        if (!effectiveTenantId.equals(existing.getTenantId())) {
            throw new com.htkeystone.common.exception.BusinessException(403, "无权移除此黑名单记录");
        }
        blacklistService.removeById(id);
        return ApiResponse.ok(null);
    }
}
