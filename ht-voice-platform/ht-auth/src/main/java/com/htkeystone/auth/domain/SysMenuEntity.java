package com.htkeystone.auth.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 菜单与权限点。
 *
 * @author Xiaohu
 */
@Getter
@Setter
public class SysMenuEntity {

    private Long id;
    private String tenantId;
    private Long parentId;
    private String menuName;
    private String menuType;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Integer sortOrder;
    private Short visible;
    private Short status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String remark;
}
