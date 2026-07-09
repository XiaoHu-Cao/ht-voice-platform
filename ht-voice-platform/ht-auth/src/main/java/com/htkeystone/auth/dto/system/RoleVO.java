package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色 VO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "系统角色")
public class RoleVO {

    private Long id;
    private String roleName;
    private String roleKey;
    private Integer sortOrder;
    private Short dataScope;
    private Short status;
    private List<Long> menuIds;
    private LocalDateTime createdAt;
    private String remark;
}
