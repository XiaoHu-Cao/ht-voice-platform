package com.htkeystone.campaign.service;

import com.htkeystone.campaign.dto.CampaignCreateRequest;
import com.htkeystone.campaign.dto.CampaignUpdateRequest;
import com.htkeystone.campaign.entity.Campaign;
import com.htkeystone.campaign.mapper.CampaignCaseMapper;
import com.htkeystone.campaign.mapper.CampaignMapper;
import com.htkeystone.common.exception.BusinessException;
import com.htkeystone.common.web.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.UUID;

/**
 * 外呼任务业务服务。
 * <p>
 * 负责任务的创建、启动/暂停/恢复/取消、统计进度等核心操作。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class CampaignService {

    /** 任务状态常量：已创建 */
    private static final String STATUS_CREATED   = "CREATED";
    /** 任务状态常量：运行中 */
    private static final String STATUS_RUNNING   = "RUNNING";
    /** 任务状态常量：已暂停 */
    private static final String STATUS_PAUSED    = "PAUSED";
    /** 任务状态常量：已完成 */
    private static final String STATUS_COMPLETED = "COMPLETED";
    /** 任务状态常量：已取消 */
    private static final String STATUS_CANCELLED = "CANCELLED";

    private final CampaignMapper campaignMapper;
    private final CampaignCaseMapper campaignCaseMapper;

    /**
     * 分页查询任务列表。
     *
     * @param tenantId 租户 ID
     * @param status   状态过滤（可选）
     * @param name     名称关键字（可选）
     * @param page     页码（从 0 开始）
     * @param size     每页条数
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<Campaign> listCampaigns(String tenantId, String status, String name, int page, int size) {
        String searchName = StringUtils.hasText(name) ? name : null;
        String searchStatus = StringUtils.hasText(status) ? status : null;
        long total = campaignMapper.countPage(tenantId, searchStatus, searchName);
        var items = campaignMapper.selectPage(tenantId, searchStatus, searchName, page * size, size);
        return PageResult.<Campaign>builder()
                .items(items)
                .total(total)
                .page(page)
                .size(size)
                .build();
    }

    /**
     * 查询任务详情（含案件统计信息）。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @return 任务详情（含统计）
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getCampaignWithStatistics(String tenantId, String taskId) {
        // 先校验任务存在且属于当前租户
        Campaign campaign = findByTenantAndId(tenantId, taskId);
        // 查询含统计的详情
        Map<String, Object> result = campaignMapper.selectWithStatistics(taskId);
        if (result == null) {
            throw new BusinessException(404, "任务不存在: " + taskId);
        }
        return result;
    }

    /**
     * 创建外呼任务，初始状态为 CREATED。
     *
     * @param tenantId 租户 ID
     * @param request  创建请求
     * @return 创建后的任务实体
     */
    @Transactional
    public Campaign createCampaign(String tenantId, CampaignCreateRequest request) {
        String id = UUID.randomUUID().toString().replace("-", "");

        Campaign campaign = Campaign.builder()
                .id(id)
                .tenantId(tenantId)
                .name(request.getName())
                .agentId(request.getAgentId())
                .status(STATUS_CREATED)
                .concurrency(request.getConcurrency() != null ? request.getConcurrency() : 10)
                .retryCount(request.getRetryCount() != null ? request.getRetryCount() : 3)
                .timeRangeStart(request.getTimeRangeStart())
                .timeRangeEnd(request.getTimeRangeEnd())
                .totalCases(0)
                .completedCases(0)
                .successCases(0)
                .createdBy(request.getCreatedBy())
                .build();
        campaignMapper.insert(campaign);
        return campaign;
    }

    /**
     * 更新任务配置（仅 CREATED / PAUSED 状态允许修改）。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @param request  更新请求
     * @return 更新后的任务实体
     */
    @Transactional
    public Campaign updateCampaign(String tenantId, String taskId, CampaignUpdateRequest request) {
        Campaign campaign = findByTenantAndId(tenantId, taskId);

        // 仅允许在 CREATED 或 PAUSED 状态下修改
        if (!STATUS_CREATED.equals(campaign.getStatus()) && !STATUS_PAUSED.equals(campaign.getStatus())) {
            throw new BusinessException(400, "仅「已创建」或「已暂停」状态的任务可修改");
        }

        if (StringUtils.hasText(request.getName())) {
            campaign.setName(request.getName());
        }
        if (StringUtils.hasText(request.getAgentId())) {
            campaign.setAgentId(request.getAgentId());
        }
        if (request.getConcurrency() != null) {
            campaign.setConcurrency(request.getConcurrency());
        }
        if (request.getRetryCount() != null) {
            campaign.setRetryCount(request.getRetryCount());
        }
        if (request.getTimeRangeStart() != null) {
            campaign.setTimeRangeStart(request.getTimeRangeStart());
        }
        if (request.getTimeRangeEnd() != null) {
            campaign.setTimeRangeEnd(request.getTimeRangeEnd());
        }

        campaignMapper.update(campaign);
        return campaign;
    }

    /**
     * 删除任务（仅 CREATED 状态允许删除）。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     */
    @Transactional
    public void deleteCampaign(String tenantId, String taskId) {
        Campaign campaign = findByTenantAndId(tenantId, taskId);
        if (!STATUS_CREATED.equals(campaign.getStatus())) {
            throw new BusinessException(400, "仅「已创建」状态的任务可删除");
        }
        // 先删除关联案件，再删除任务
        campaignCaseMapper.deleteByCampaignId(taskId);
        campaignMapper.deleteByIdAndTenantId(taskId, tenantId);
    }

    /**
     * 启动任务：CREATED → RUNNING。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @return 更新后的任务实体
     */
    @Transactional
    public Campaign startCampaign(String tenantId, String taskId) {
        Campaign campaign = findByTenantAndId(tenantId, taskId);
        if (!STATUS_CREATED.equals(campaign.getStatus())) {
            throw new BusinessException(400, "仅「已创建」状态的任务可启动");
        }
        campaign.setStatus(STATUS_RUNNING);
        campaignMapper.update(campaign);
        return campaign;
    }

    /**
     * 暂停任务：RUNNING → PAUSED。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @return 更新后的任务实体
     */
    @Transactional
    public Campaign pauseCampaign(String tenantId, String taskId) {
        Campaign campaign = findByTenantAndId(tenantId, taskId);
        if (!STATUS_RUNNING.equals(campaign.getStatus())) {
            throw new BusinessException(400, "仅「运行中」状态的任务可暂停");
        }
        campaign.setStatus(STATUS_PAUSED);
        campaignMapper.update(campaign);
        return campaign;
    }

    /**
     * 恢复任务：PAUSED → RUNNING。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @return 更新后的任务实体
     */
    @Transactional
    public Campaign resumeCampaign(String tenantId, String taskId) {
        Campaign campaign = findByTenantAndId(tenantId, taskId);
        if (!STATUS_PAUSED.equals(campaign.getStatus())) {
            throw new BusinessException(400, "仅「已暂停」状态的任务可恢复");
        }
        campaign.setStatus(STATUS_RUNNING);
        campaignMapper.update(campaign);
        return campaign;
    }

    /**
     * 取消任务：CREATED / RUNNING / PAUSED → CANCELLED。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @return 更新后的任务实体
     */
    @Transactional
    public Campaign cancelCampaign(String tenantId, String taskId) {
        Campaign campaign = findByTenantAndId(tenantId, taskId);
        String status = campaign.getStatus();
        if (STATUS_COMPLETED.equals(status) || STATUS_CANCELLED.equals(status)) {
            throw new BusinessException(400, "已完成或已取消的任务不可再次取消");
        }
        campaign.setStatus(STATUS_CANCELLED);
        campaignMapper.update(campaign);
        return campaign;
    }

    /**
     * 刷新任务统计（从 campaign_cases 聚合）。
     * <p>
     * 使用 {@link CampaignMapper#selectById(String)} 查询任务，
     * 避免 {@code tenant_id = NULL} 导致 SQL 永远返回空结果。
     *
     * @param taskId 任务 ID
     */
    @Transactional
    public void refreshStatistics(String taskId) {
        // 使用不带租户过滤的 selectById，避免传 null tenantId 导致 SQL 条件 tenant_id = NULL 永远为 false
        Campaign campaign = campaignMapper.selectById(taskId);
        if (campaign == null) {
            return;
        }
        // 从案件表聚合统计
        var statusCounts = campaignCaseMapper.countByStatus(taskId);
        int total = 0;
        int completed = 0;
        int success = 0;
        for (var row : statusCounts) {
            String s = (String) row.get("status");
            int cnt = ((Number) row.get("cnt")).intValue();
            total += cnt;
            if ("SUCCESS".equals(s)) {
                success += cnt;
                completed += cnt;
            } else if ("FAILED".equals(s)) {
                completed += cnt;
            }
        }
        campaign.setTotalCases(total);
        campaign.setCompletedCases(completed);
        campaign.setSuccessCases(success);
        campaignMapper.updateStatistics(campaign);
    }

    /**
     * 按租户和 ID 查找任务，不存在抛 404。
     */
    private Campaign findByTenantAndId(String tenantId, String id) {
        Campaign campaign = campaignMapper.selectByIdAndTenantId(id, tenantId);
        if (campaign == null) {
            throw new BusinessException(404, "任务不存在: " + id);
        }
        return campaign;
    }
}
