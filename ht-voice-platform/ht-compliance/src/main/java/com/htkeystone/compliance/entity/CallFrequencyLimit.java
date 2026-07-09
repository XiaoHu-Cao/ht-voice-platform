package com.htkeystone.compliance.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 呼叫频次限制实体，对应 call_frequency_limits 表。
 * <p>
 * 控制每个租户对同一被叫号码的呼叫频率上限，包括每日/每周最大呼叫次数及冷却时间。
 * 拨号前合规检查时会查询该表，超限则拦截呼叫。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallFrequencyLimit {

    /** 自增主键 */
    private Long id;

    /** 租户 ID，多租户隔离 */
    private String tenantId;

    /** 每日最大呼叫次数（同一被叫号码） */
    private Integer maxCallsPerDay;

    /** 每周最大呼叫次数（同一被叫号码） */
    private Integer maxCallsPerWeek;

    /** 冷却时间（小时），上次挂断后多久才可再次拨打 */
    private Integer coolingPeriodHours;

    /** 记录创建时间 */
    private OffsetDateTime createdAt;

    /** 记录最后更新时间 */
    private OffsetDateTime updatedAt;
}
