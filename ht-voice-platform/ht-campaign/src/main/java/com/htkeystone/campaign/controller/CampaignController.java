package com.htkeystone.campaign.controller;

import com.htkeystone.campaign.dto.CampaignCaseImportRequest;
import com.htkeystone.campaign.dto.CampaignCreateRequest;
import com.htkeystone.campaign.dto.CampaignUpdateRequest;
import com.htkeystone.campaign.entity.Campaign;
import com.htkeystone.campaign.service.CampaignCaseService;
import com.htkeystone.campaign.service.CampaignService;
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

import java.util.Map;

/**
 * 外呼任务 REST API。
 * <p>
 * 提供外呼任务的 CRUD、状态流转（启动/暂停/恢复/取消）、案件导入及统计功能。
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Tag(name = "外呼任务管理", description = "外呼任务 CRUD、状态流转、案件导入与统计")
@RestController
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    /** 默认租户 ID（当请求头未传时使用） */
    private static final String DEFAULT_TENANT = "default";

    private final CampaignService campaignService;
    private final CampaignCaseService campaignCaseService;

    /**
     * 任务列表（分页）。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param status   状态过滤（可选）
     * @param name     名称模糊搜索（可选）
     * @param page     页码，从 0 开始
     * @param size     每页条数
     * @return 分页任务列表
     */
    @Operation(summary = "任务列表", description = "分页查询外呼任务，支持按状态和名称筛选")
    @GetMapping("/tasks")
    public ApiResponse<PageResult<Campaign>> listTasks(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务状态：CREATED / RUNNING / PAUSED / COMPLETED / CANCELLED") @RequestParam(required = false) String status,
            @Parameter(description = "任务名称（模糊搜索）") @RequestParam(required = false) String name,
            @Parameter(description = "页码，从 0 开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {
        PageResult<Campaign> result = campaignService.listCampaigns(resolveTenant(tenantId), status, name, page, size);
        return ApiResponse.ok(result);
    }

    /**
     * 任务详情（含案件统计）。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 任务详情（含统计信息）
     */
    @Operation(summary = "任务详情", description = "查询单个任务详情，包含案件统计信息")
    @GetMapping("/tasks/{taskId}")
    public ApiResponse<Map<String, Object>> getTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        Map<String, Object> detail = campaignService.getCampaignWithStatistics(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(detail);
    }

    /**
     * 创建任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param request  创建请求体
     * @return 创建后的任务实体
     */
    @Operation(summary = "创建任务", description = "创建外呼任务，初始状态为 CREATED")
    @PostMapping("/tasks")
    public ApiResponse<Campaign> createTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Valid @RequestBody CampaignCreateRequest request) {
        Campaign campaign = campaignService.createCampaign(resolveTenant(tenantId), request);
        return ApiResponse.ok(campaign);
    }

    /**
     * 更新任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @param request  更新请求体
     * @return 更新后的任务实体
     */
    @Operation(summary = "更新任务", description = "更新任务配置，仅 CREATED / PAUSED 状态允许修改")
    @PutMapping("/tasks/{taskId}")
    public ApiResponse<Campaign> updateTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId,
            @Valid @RequestBody CampaignUpdateRequest request) {
        Campaign campaign = campaignService.updateCampaign(resolveTenant(tenantId), taskId, request);
        return ApiResponse.ok(campaign);
    }

    /**
     * 删除任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 操作结果
     */
    @Operation(summary = "删除任务", description = "删除外呼任务，仅 CREATED 状态允许删除")
    @DeleteMapping("/tasks/{taskId}")
    public ApiResponse<Void> deleteTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        campaignService.deleteCampaign(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(null);
    }

    /**
     * 启动任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 启动后的任务实体
     */
    @Operation(summary = "启动任务", description = "将 CREATED 状态的任务启动，状态变为 RUNNING")
    @PostMapping("/tasks/{taskId}/start")
    public ApiResponse<Campaign> startTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        Campaign campaign = campaignService.startCampaign(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(campaign);
    }

    /**
     * 暂停任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 暂停后的任务实体
     */
    @Operation(summary = "暂停任务", description = "将 RUNNING 状态的任务暂停，状态变为 PAUSED")
    @PostMapping("/tasks/{taskId}/pause")
    public ApiResponse<Campaign> pauseTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        Campaign campaign = campaignService.pauseCampaign(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(campaign);
    }

    /**
     * 恢复任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 恢复后的任务实体
     */
    @Operation(summary = "恢复任务", description = "将 PAUSED 状态的任务恢复，状态变为 RUNNING")
    @PostMapping("/tasks/{taskId}/resume")
    public ApiResponse<Campaign> resumeTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        Campaign campaign = campaignService.resumeCampaign(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(campaign);
    }

    /**
     * 取消任务。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 取消后的任务实体
     */
    @Operation(summary = "取消任务", description = "取消任务，状态变为 CANCELLED（已完成/已取消的不可操作）")
    @PostMapping("/tasks/{taskId}/cancel")
    public ApiResponse<Campaign> cancelTask(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        Campaign campaign = campaignService.cancelCampaign(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(campaign);
    }

    /**
     * 导入案件。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @param request  案件 ID 列表
     * @return 导入的案件数
     */
    @Operation(summary = "导入案件", description = "批量导入案件到外呼任务，仅 CREATED 状态允许导入")
    @PostMapping("/tasks/{taskId}/import-cases")
    public ApiResponse<Map<String, Object>> importCases(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId,
            @Valid @RequestBody CampaignCaseImportRequest request) {
        int count = campaignCaseService.importCases(resolveTenant(tenantId), taskId, request.getCaseIds());
        return ApiResponse.ok(Map.of("imported", count));
    }

    /**
     * 任务统计。
     *
     * @param tenantId 租户 ID（请求头，可选）
     * @param taskId   任务 ID
     * @return 统计信息（含各状态案件数）
     */
    @Operation(summary = "任务统计", description = "查询任务的统计信息，包含各状态案件数量")
    @GetMapping("/tasks/{taskId}/statistics")
    public ApiResponse<Map<String, Object>> getStatistics(
            @Parameter(description = "租户 ID") @RequestHeader(value = ServiceConstants.HEADER_TENANT_ID, required = false) String tenantId,
            @Parameter(description = "任务 ID", required = true) @PathVariable String taskId) {
        Map<String, Object> stats = campaignService.getCampaignWithStatistics(resolveTenant(tenantId), taskId);
        return ApiResponse.ok(stats);
    }

    /**
     * 解析租户 ID，为空时使用默认值。
     */
    private String resolveTenant(String tenantId) {
        return (tenantId == null || tenantId.isBlank()) ? DEFAULT_TENANT : tenantId;
    }
}
