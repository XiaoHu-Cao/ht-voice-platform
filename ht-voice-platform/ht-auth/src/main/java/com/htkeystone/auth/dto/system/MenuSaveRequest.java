package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 菜单保存请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "菜单保存请求")
public class MenuSaveRequest {

    private Long parentId;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 64)
    private String menuName;

    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    @Size(max = 256)
    private String path;

    @Size(max = 256)
    private String component;

    @Size(max = 128)
    private String perms;

    @Size(max = 64)
    private String icon;

    private Integer sortOrder;

    private Short visible;

    private Short status;

    @Size(max = 512)
    private String remark;
}
