package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 菜单管理树节点（含状态字段）。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "菜单管理节点")
public class MenuManageVO {

    private Long id;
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
    private String remark;
    private List<MenuManageVO> children;
}
