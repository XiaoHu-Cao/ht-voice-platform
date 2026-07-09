package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 部门保存请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "部门保存请求")
public class DeptSaveRequest {

    private Long parentId;

    @NotBlank(message = "部门名称不能为空")
    @Size(max = 64)
    private String deptName;

    @Size(max = 64)
    private String deptCode;

    private Integer sortOrder;

    @Size(max = 64)
    private String leader;

    @Size(max = 20)
    private String phone;

    @Size(max = 128)
    private String email;

    private Short status;

    @Size(max = 512)
    private String remark;
}
