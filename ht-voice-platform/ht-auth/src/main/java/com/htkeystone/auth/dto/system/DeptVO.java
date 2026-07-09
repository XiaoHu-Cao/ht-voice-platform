package com.htkeystone.auth.dto.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 部门树节点 VO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "部门节点")
public class DeptVO {

    private Long id;
    private Long parentId;
    private String deptName;
    private String deptCode;
    private Integer sortOrder;
    private String leader;
    private String phone;
    private String email;
    private Short status;
    private String remark;
    private List<DeptVO> children;
}
