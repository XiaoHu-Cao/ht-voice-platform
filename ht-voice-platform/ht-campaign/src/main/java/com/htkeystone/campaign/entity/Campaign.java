package com.htkeystone.campaign.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 外呼任务实体，对应 campaigns 表。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Campaign {

    /** 任务主键（UUID 去横线） */
    private String id;

    /** 租户 ID */
    private String tenantId;

    /** 任务名称 */
    private String name;

    /** 关联智能体 ID */
    private String agentId;

    /** 任务状态：CREATED / RUNNING / PAUSED / COMPLETED / CANCELLED */
    private String status;

    /** 最大并发外呼数 */
    private Integer concurrency;

    /** 失败后最大重呼次数 */
    private Integer retryCount;

    /** 允许外呼的起始时间（每日） */
    private LocalTime timeRangeStart;

    /** 允许外呼的结束时间（每日） */
    private LocalTime timeRangeEnd;

    /** 案件总数 */
    private Integer totalCases;

    /** 已完成案件数 */
    private Integer completedCases;

    /** 成功案件数 */
    private Integer successCases;

    /** 创建人 */
    private String createdBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 最后更新时间 */
    private LocalDateTime updatedAt;
}
