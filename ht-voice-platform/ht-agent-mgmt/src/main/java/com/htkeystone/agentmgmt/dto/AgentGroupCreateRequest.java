package com.htkeystone.agentmgmt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建智能体分组请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "创建智能体分组请求")
public class AgentGroupCreateRequest {

    @Schema(description = "分组名称", example = "催收组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分组名称不能为空")
    @Size(max = 64, message = "分组名称最长 64 字符")
    private String name;

    @Schema(description = "排序序号，越小越靠前", example = "0")
    private Integer sortOrder;
}
