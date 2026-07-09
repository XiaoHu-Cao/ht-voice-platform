package com.htkeystone.contact.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * 客户基本信息实体，对应 contacts 表。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contact {

    /** 自增主键 */
    private Long id;

    /** 租户 ID */
    private String tenantId;

    /** 客户姓名 */
    private String name;

    /** 手机号码 */
    private String phone;

    /** 身份证号（脱敏存储） */
    private String idCard;

    /** 联系地址 */
    private String address;

    /** 记录创建时间 */
    private OffsetDateTime createdAt;

    /** 记录更新时间 */
    private OffsetDateTime updatedAt;
}
