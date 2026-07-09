package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户列表/详情 VO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "系统用户")
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Short gender;
    private Short status;
    private List<Long> roleIds;
    private List<String> roleNames;
    private List<Long> deptIds;
    private List<String> deptNames;
    private LocalDateTime createdAt;
    private String remark;
}
