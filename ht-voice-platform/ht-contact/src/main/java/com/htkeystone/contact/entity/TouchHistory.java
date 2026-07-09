package com.htkeystone.contact.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 触达历史实体，对应 touch_history 表。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TouchHistory {

    /** 自增主键 */
    private Long id;

    /** 租户 ID */
    private String tenantId;

    /** 关联案件 ID */
    private Long caseId;

    /** 触达渠道：PHONE / SMS / AI_CALL / LETTER / VISIT */
    private String channel;

    /** 触达结果：SUCCESS / NO_ANSWER / BUSY / REJECTED / INVALID */
    private String result;

    /** 触达时间 */
    private OffsetDateTime attemptTime;

    /** 操作人 ID（坐席/系统） */
    private String operatorId;

    /** 触达摘要/备注 */
    private String summary;
}
