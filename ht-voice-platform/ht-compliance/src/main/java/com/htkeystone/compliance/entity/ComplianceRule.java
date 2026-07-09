package com.htkeystone.compliance.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 合规规则实体，对应 compliance_rules 表。
 * <p>
 * 存储各租户的合规校验规则，如禁呼时段、频次限制、黑名单策略等。
 * 规则配置以 JSONB 形式存储，不同类型对应不同结构。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceRule {

    /** 自增主键 */
    private Long id;

    /** 租户 ID，多租户隔离 */
    private String tenantId;

    /**
     * 规则类型：
     * <ul>
     *   <li>TIME_RESTRICT — 禁呼时段</li>
     *   <li>FREQUENCY — 频次限制</li>
     *   <li>BLACKLIST — 黑名单策略</li>
     * </ul>
     */
    private String ruleType;

    /** 规则配置，JSONB 字符串 */
    private String ruleConfig;

    /** 是否启用：true=启用，false=停用 */
    private Boolean isEnabled;

    /** 记录创建时间 */
    private OffsetDateTime createdAt;

    /** 记录最后更新时间 */
    private OffsetDateTime updatedAt;
}
