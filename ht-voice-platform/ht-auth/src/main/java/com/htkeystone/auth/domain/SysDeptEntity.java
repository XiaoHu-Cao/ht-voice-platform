package com.htkeystone.auth.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 部门。
 *
 * @author Xiaohu
 */
@Getter
@Setter
public class SysDeptEntity {

    private Long id;
    private String tenantId;
    private Long parentId;
    private String ancestors;
    private String deptName;
    private String deptCode;
    private Integer sortOrder;
    private String leader;
    private String phone;
    private String email;
    private Short status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String remark;
}
