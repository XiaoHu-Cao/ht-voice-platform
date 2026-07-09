package com.htkeystone.agentmgmt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智能体分组对外 VO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "智能体分组")
public class AgentGroupVO {

    @Schema(description = "分组 ID")
    private String id;

    @Schema(description = "租户 ID")
    private String tenantId;

    @Schema(description = "分组名称")
    private String name;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "是否为默认分组")
    private Boolean isDefault;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
