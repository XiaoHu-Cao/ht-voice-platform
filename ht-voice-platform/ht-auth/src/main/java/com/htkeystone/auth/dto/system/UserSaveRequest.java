package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户创建/更新请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "用户保存请求")
public class UserSaveRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(max = 64)
    private String username;

    @Size(min = 6, max = 64)
    @Schema(description = "密码，创建时必填，更新时可选")
    private String password;

    @Size(max = 64)
    private String nickname;

    @Size(max = 128)
    private String email;

    @Size(max = 20)
    private String phone;

    private Short gender;

    private Short status;

    private List<Long> roleIds;

    private List<Long> deptIds;

    @Size(max = 512)
    private String remark;
}
