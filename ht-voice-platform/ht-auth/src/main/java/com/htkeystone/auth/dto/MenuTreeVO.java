package com.htkeystone.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 前端路由菜单树节点。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "路由菜单节点")
public class MenuTreeVO {

    @Schema(description = "菜单 ID")
    private Long id;

    @Schema(description = "父菜单 ID")
    private Long parentId;

    @Schema(description = "菜单名称")
    private String menuName;

    @Schema(description = "菜单类型 M/C/F")
    private String menuType;

    @Schema(description = "路由路径")
    private String path;

    @Schema(description = "前端组件")
    private String component;

    @Schema(description = "权限标识")
    private String perms;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "子菜单")
    private List<MenuTreeVO> children;
}
