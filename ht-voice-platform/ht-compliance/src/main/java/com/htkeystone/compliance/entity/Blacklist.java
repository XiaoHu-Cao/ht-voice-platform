package com.htkeystone.compliance.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 黑名单实体，对应 blacklist 表。
 * <p>
 * 记录被禁止外呼的号码，支持设置过期时间（NULL 表示永久有效）。
 * 拨号前合规检查时会查询该表，命中则拦截呼叫。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Blacklist {

    /** 自增主键 */
    private Long id;

    /** 租户 ID，多租户隔离 */
    private String tenantId;

    /** 被叫号码（手机号/座机号） */
    private String phone;

    /** 加入黑名单原因 */
    private String reason;

    /** 添加人账号或系统标识 */
    private String addedBy;

    /** 添加时间 */
    private OffsetDateTime addedAt;

    /** 过期时间，NULL 表示永久有效 */
    private OffsetDateTime expiresAt;
}
