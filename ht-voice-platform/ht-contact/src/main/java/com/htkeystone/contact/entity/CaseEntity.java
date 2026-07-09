package com.htkeystone.contact.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 案件信息实体，对应 cases 表。
 * <p>
 * 命名 {@code CaseEntity} 以避免与 Java 保留字 / 常见类名冲突。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseEntity {

    /** 自增主键 */
    private Long id;

    /** 租户 ID */
    private String tenantId;

    /** 关联客户 ID */
    private Long contactId;

    /** 债务人姓名 */
    private String debtorName;

    /** 欠款总金额 */
    private BigDecimal totalAmount;

    /** 本金金额 */
    private BigDecimal principalAmount;

    /** 利息金额 */
    private BigDecimal interestAmount;

    /** 罚息/违约金金额 */
    private BigDecimal penaltyAmount;

    /** 逾期天数 */
    private Integer overdueDays;

    /** 产品类型（如信用卡、消费贷等） */
    private String productType;

    /** 合同编号 */
    private String contractNo;

    /** 案件状态：PENDING / IN_PROGRESS / RESOLVED / CLOSED */
    private String status;

    /**  assigned 催收员 ID */
    private String assignedCollectorId;

    /** 软删除标记 */
    private Boolean deleted;

    /** 记录创建时间 */
    private OffsetDateTime createdAt;

    /** 记录更新时间 */
    private OffsetDateTime updatedAt;
}
