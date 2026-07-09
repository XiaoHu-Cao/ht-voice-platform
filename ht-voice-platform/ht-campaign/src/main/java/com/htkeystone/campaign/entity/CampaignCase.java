package com.htkeystone.campaign.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 任务-案件关联实体，对应 campaign_cases 表。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignCase {

    /** 关联记录主键 */
    private String id;

    /** 租户 ID */
    private String tenantId;

    /** 所属任务 ID */
    private String campaignId;

    /** 案件 ID（来自 ht-contact） */
    private String caseId;

    /** 案件状态：PENDING / CALLING / SUCCESS / FAILED / RETRY */
    private String status;

    /** 已呼叫次数 */
    private Integer callCount;

    /** 最后一次呼叫时间 */
    private LocalDateTime lastCallTime;

    /** 呼叫结果描述 */
    private String result;

    /** 下次重呼时间 */
    private LocalDateTime nextRetryTime;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
