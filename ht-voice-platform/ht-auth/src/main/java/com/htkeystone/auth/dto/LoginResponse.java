package com.htkeystone.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 登录成功响应。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "登录成功响应")
public class LoginResponse {

    @Schema(description = "访问 Token")
    private String accessToken;

    @Schema(description = "Token 类型", example = "Bearer")
    private String tokenType;

    @Schema(description = "过期秒数")
    private Long expiresIn;

    @Schema(description = "用户信息")
    private UserProfileVO user;
}
