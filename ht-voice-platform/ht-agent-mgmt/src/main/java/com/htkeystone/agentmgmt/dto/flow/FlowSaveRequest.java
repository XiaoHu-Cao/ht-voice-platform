package com.htkeystone.agentmgmt.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 保存流程设计请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "保存业务智能体流程")
public class FlowSaveRequest {

    @NotNull(message = "flowDefinition 不能为空")
    @Schema(description = "流程 DSL JSON", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> flowDefinition;
}
