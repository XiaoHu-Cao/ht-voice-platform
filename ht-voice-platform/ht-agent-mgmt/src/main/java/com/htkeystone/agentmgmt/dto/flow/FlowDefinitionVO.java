package com.htkeystone.agentmgmt.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 业务智能体流程设计态定义（flow_def）。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "业务智能体流程设计定义")
public class FlowDefinitionVO {

    @Schema(description = "智能体 ID")
    private String agentId;

    @Schema(description = "智能体名称")
    private String agentName;

    @Schema(description = "智能体版本")
    private Integer agentVersion;

    @Schema(description = "智能体状态")
    private String agentStatus;

    @Schema(description = "流程 DSL JSON")
    private Map<String, Object> flowDefinition;

    @Schema(description = "是否已编译发布")
    private Boolean published;
}
