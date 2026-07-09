package com.htkeystone.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 当前用户资料。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "用户资料")
public class UserProfileVO {

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "租户 ID")
    private String tenantId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "角色标识列表")
    private List<String> roles;

    @Schema(description = "部门名称列表")
    private List<String> depts;

    @Schema(description = "权限标识列表")
    private List<String> permissions;
}
