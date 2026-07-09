package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 角色保存请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "角色保存请求")
public class RoleSaveRequest {

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 64)
    private String roleName;

    @NotBlank(message = "角色标识不能为空")
    @Size(max = 64)
    private String roleKey;

    private Integer sortOrder;

    private Short dataScope;

    private Short status;

    private List<Long> menuIds;

    @Size(max = 512)
    private String remark;
}
