package com.htkeystone.contact.controller;

import com.htkeystone.common.constant.ServiceConstants;
import com.htkeystone.common.web.ApiResponse;
import com.htkeystone.common.web.PageResult;
import com.htkeystone.contact.dto.CaseCreateRequest;
import com.htkeystone.contact.dto.CaseQuery;
import com.htkeystone.contact.dto.CaseUpdateRequest;
import com.htkeystone.contact.dto.ContactImportRequest;
import com.htkeystone.contact.dto.PublicSeaQuery;
import com.htkeystone.contact.entity.CaseEntity;
import com.htkeystone.contact.entity.Contact;
import com.htkeystone.contact.entity.TouchHistory;
import com.htkeystone.contact.service.CaseService;
import com.htkeystone.contact.service.ContactService;
import com.htkeystone.contact.service.TouchHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
 * 案件/客户 REST API。
 * <p>
 * 提供案件 CRUD、欠款查询、触达历史、客户导入及公海客户列表等能力。
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Slf4j
@Tag(name = "案件与客户", description = "案件 CRUD、欠款查询、触达历史、客户导入、公海客户")
@RestController
@RequestMapping("/api/v1/contacts")
@RequiredArgsConstructor
public class CaseController {

    private static final String DEFAULT_TENANT = "default";

    private final CaseService caseService;
    private final ContactService contactService;
    private final TouchHistoryService touchHistoryService;

    /**
     * 案件列表（分页、筛选）。
     *
     * @param tenantId 租户 ID
     * @param query    查询条件
     * @return 分页结果
     */
    @Operation(summary = "案件列表", description = "支持按状态、债务人姓名、合同编号、产品类型筛选，分页返回")
    @GetMapping("/cases")
    public ApiResponse<PageResult<CaseEntity>> listCases(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "债务人姓名模糊搜索") @RequestParam(required = false) String debtorName,
            @Parameter(description = "合同编号") @RequestParam(required = false) String contractNo,
            @Parameter(description = "产品类型") @RequestParam(required = false) String productType,
            @Parameter(description = "页码，从 0 开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {
        CaseQuery query = CaseQuery.builder()
                .status(status)
                .debtorName(debtorName)
                .contractNo(contractNo)
                .productType(productType)
                .page(page)
                .size(size)
                .build();
        return ApiResponse.ok(caseService.listCases(resolveTenant(tenantId), query));
    }

    /**
     * 案件详情。
     *
     * @param tenantId 租户 ID
     * @param caseId   案件 ID
     * @return 案件实体
     */
    @Operation(summary = "案件详情")
    @GetMapping("/cases/{caseId}")
    public ApiResponse<CaseEntity> getCase(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "案件 ID", required = true) @PathVariable Long caseId) {
        return ApiResponse.ok(caseService.getCase(resolveTenant(tenantId), caseId));
    }

    /**
     * 创建案件。
     *
     * @param tenantId 租户 ID
     * @param request  创建请求
     * @return 新建案件实体
     */
    @Operation(summary = "创建案件", description = "自动计算 totalAmount = principal + interest + penalty")
    @PostMapping("/cases")
    public ApiResponse<CaseEntity> createCase(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Valid @RequestBody CaseCreateRequest request) {
        return ApiResponse.ok(caseService.createCase(resolveTenant(tenantId), request));
    }

    /**
     * 更新案件。
     *
     * @param tenantId 租户 ID
     * @param caseId   案件 ID
     * @param request  更新请求
     * @return 更新后的案件实体
     */
    @Operation(summary = "更新案件")
    @PutMapping("/cases/{caseId}")
    public ApiResponse<CaseEntity> updateCase(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "案件 ID", required = true) @PathVariable Long caseId,
            @Valid @RequestBody CaseUpdateRequest request) {
        return ApiResponse.ok(caseService.updateCase(resolveTenant(tenantId), caseId, request));
    }

    /**
     * 删除案件（软删除）。
     *
     * @param tenantId 租户 ID
     * @param caseId   案件 ID
     * @return 操作结果
     */
    @Operation(summary = "删除案件", description = "软删除：标记 deleted = TRUE")
    @DeleteMapping("/cases/{caseId}")
    public ApiResponse<Void> deleteCase(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "案件 ID", required = true) @PathVariable Long caseId) {
        caseService.deleteCase(resolveTenant(tenantId), caseId);
        return ApiResponse.ok(null);
    }

    /**
     * 欠款信息。
     *
     * @param caseId 案件 ID
     * @return 欠款详情 Map
     */
    @Operation(summary = "欠款信息", description = "查询案件欠款详情，含本金、利息、罚息、逾期天数等")
    @GetMapping("/cases/{caseId}/debt")
    public ApiResponse<Map<String, Object>> getDebt(
            @Parameter(description = "案件 ID", required = true) @PathVariable Long caseId) {
        return ApiResponse.ok(caseService.getDebtInfo(caseId));
    }

    /**
     * 触达历史。
     *
     * @param caseId 案件 ID
     * @param limit  返回条数上限
     * @return 触达历史列表
     */
    @Operation(summary = "触达历史", description = "按案件 ID 查询触达记录，按时间降序")
    @GetMapping("/cases/{caseId}/touch-history")
    public ApiResponse<List<TouchHistory>> getTouchHistory(
            @Parameter(description = "案件 ID", required = true) @PathVariable Long caseId,
            @Parameter(description = "返回条数上限，默认 50") @RequestParam(required = false, defaultValue = "50") Integer limit) {
        return ApiResponse.ok(touchHistoryService.listByCaseId(caseId, limit));
    }

    /**
     * 批量导入客户。
     *
     * @param tenantId 租户 ID
     * @param request  导入请求
     * @return 导入结果（imported: 成功数量, failed: 失败数量）
     */
    @Operation(summary = "批量导入客户", description = "按手机号去重，跳过已存在客户")
    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importContacts(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Valid @RequestBody ContactImportRequest request) {
        int count = contactService.batchImport(resolveTenant(tenantId), request);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("imported", count);
        result.put("failed", 0);
        return ApiResponse.ok(result, "成功导入 " + count + " 个客户");
    }

    /**
     * 公海客户列表。
     * <p>
     * 公海客户即未分配催收员（无关联案件）的客户。
     *
     * @param tenantId 租户 ID
     * @param name     姓名模糊搜索
     * @param phone    手机号
     * @param page     页码
     * @param size     每页条数
     * @return 分页结果
     */
    @Operation(summary = "公海客户列表", description = "查询未分配催收员的客户，支持按姓名、手机号筛选")
    @GetMapping("/public-sea")
    public ApiResponse<PageResult<Contact>> listPublicSea(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "姓名模糊搜索") @RequestParam(required = false) String name,
            @Parameter(description = "手机号码") @RequestParam(required = false) String phone,
            @Parameter(description = "页码，从 0 开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {
        PublicSeaQuery query = PublicSeaQuery.builder()
                .name(name)
                .phone(phone)
                .page(page)
                .size(size)
                .build();
        return ApiResponse.ok(contactService.listPublicSea(resolveTenant(tenantId), query));
    }

    /**
     * 解析租户 ID，若为空则使用默认值。
     */
    private String resolveTenant(String tenantId) {
        return (tenantId == null || tenantId.isBlank()) ? DEFAULT_TENANT : tenantId;
    }
}
