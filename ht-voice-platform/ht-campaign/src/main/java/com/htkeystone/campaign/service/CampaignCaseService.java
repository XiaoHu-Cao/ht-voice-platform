package com.htkeystone.campaign.service;

import com.htkeystone.campaign.entity.Campaign;
import com.htkeystone.campaign.entity.CampaignCase;
import com.htkeystone.campaign.mapper.CampaignCaseMapper;
import com.htkeystone.campaign.mapper.CampaignMapper;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 任务-案件关联业务服务。
 * <p>
 * 负责批量导入案件、更新呼叫状态、重呼调度等操作。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class CampaignCaseService {

    /** 案件状态常量：待处理 */
    private static final String CASE_STATUS_PENDING = "PENDING";

    private final CampaignCaseMapper campaignCaseMapper;
    private final CampaignMapper campaignMapper;
    private final CampaignService campaignService;

    /**
     * 批量导入案件到指定任务。
     * <p>
     * 仅允许 CREATED 状态的任务导入案件。导入后自动刷新任务统计。
     *
     * @param tenantId 租户 ID
     * @param taskId   任务 ID
     * @param caseIds  案件 ID 列表
     * @return 成功导入的案件数
     */
    @Transactional
    public int importCases(String tenantId, String taskId, List<String> caseIds) {
        // 校验任务存在且属于当前租户
        Campaign campaign = campaignMapper.selectByIdAndTenantId(taskId, tenantId);
        if (campaign == null) {
            throw new BusinessException(404, "任务不存在: " + taskId);
        }
        if (!"CREATED".equals(campaign.getStatus())) {
            throw new BusinessException(400, "仅「已创建」状态的任务可导入案件");
        }

        // 构建待插入的案件关联记录
        List<CampaignCase> newCases = new ArrayList<>();
        for (String caseId : caseIds) {
            CampaignCase campaignCase = CampaignCase.builder()
                    .id(UUID.randomUUID().toString().replace("-", ""))
                    .tenantId(tenantId)
                    .campaignId(taskId)
                    .caseId(caseId)
                    .status(CASE_STATUS_PENDING)
                    .callCount(0)
                    .build();
            newCases.add(campaignCase);
        }

        // 批量插入（每批最多 500 条，避免 SQL 过长）
        int batchSize = 500;
        for (int i = 0; i < newCases.size(); i += batchSize) {
            int end = Math.min(i + batchSize, newCases.size());
            campaignCaseMapper.batchInsert(newCases.subList(i, end));
        }

        // 刷新任务统计
        campaignService.refreshStatistics(taskId);

        return newCases.size();
    }

    /**
     * 更新案件呼叫状态及结果。
     * <p>
     * 由通话结束后的 MQ 消费者调用，更新单条案件的呼叫结果。
     *
     * @param caseRecordId 案件关联记录 ID
     * @param status       新状态（SUCCESS / FAILED / RETRY）
     * @param result       呼叫结果描述
     */
    @Transactional
    public void updateCallStatus(String caseRecordId, String status, String result) {
        CampaignCase campaignCase = campaignCaseMapper.selectById(caseRecordId);
        if (campaignCase == null) {
            throw new BusinessException(404, "案件关联记录不存在: " + caseRecordId);
        }

        int newCallCount = campaignCase.getCallCount() + 1;
        LocalDateTime now = LocalDateTime.now();

        campaignCaseMapper.updateCallResult(caseRecordId, status, newCallCount, now, result);

        // 刷新所属任务的统计
        campaignService.refreshStatistics(campaignCase.getCampaignId());
    }

    /**
     * 设置案件下次重呼时间。
     * <p>
     * 当呼叫失败且未超过最大重呼次数时，由调度逻辑调用此方法设置下次重呼时间。
     *
     * @param caseRecordId  案件关联记录 ID
     * @param nextRetryTime 下次重呼时间
     */
    @Transactional
    public void scheduleRetry(String caseRecordId, LocalDateTime nextRetryTime) {
        CampaignCase campaignCase = campaignCaseMapper.selectById(caseRecordId);
        if (campaignCase == null) {
            throw new BusinessException(404, "案件关联记录不存在: " + caseRecordId);
        }
        campaignCaseMapper.updateRetryTime(caseRecordId, nextRetryTime);
    }

    /**
     * 查询任务下的案件列表。
     *
     * @param taskId 任务 ID
     * @param status 状态过滤（可选，null 表示不限）
     * @return 案件列表
     */
    @Transactional(readOnly = true)
    public List<CampaignCase> listCasesByTask(String taskId, String status) {
        return campaignCaseMapper.selectByCampaignId(taskId, status);
    }
}
