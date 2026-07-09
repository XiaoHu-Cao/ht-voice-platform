package com.htkeystone.auth.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 角色。
 *
 * @author Xiaohu
 */
@Getter
@Setter
public class SysRoleEntity {

    private Long id;
    private String tenantId;
    private String roleName;
    private String roleKey;
    private Integer sortOrder;
    private Short dataScope;
    private Short status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String remark;
}
