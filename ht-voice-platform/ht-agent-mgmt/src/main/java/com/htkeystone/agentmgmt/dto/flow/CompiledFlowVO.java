package com.htkeystone.agentmgmt.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 流程编译产物（运行时加载）。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "流程编译产物")
public class CompiledFlowVO {

    @Schema(description = "智能体 ID")
    private String agentConfigId;

    @Schema(description = "智能体版本")
    private Integer version;

    @Schema(description = "workflowKey")
    private String workflowKey;

    @Schema(description = "编译产物 JSON")
    private Map<String, Object> compiledFlow;
}
