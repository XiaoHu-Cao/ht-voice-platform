package com.htkeystone.auth.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统用户。
 *
 * @author Xiaohu
 */
@Getter
@Setter
public class SysUserEntity {

    private Long id;
    private String tenantId;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private Short gender;
    private Short status;
    private String loginIp;
    private LocalDateTime loginTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String remark;
}
