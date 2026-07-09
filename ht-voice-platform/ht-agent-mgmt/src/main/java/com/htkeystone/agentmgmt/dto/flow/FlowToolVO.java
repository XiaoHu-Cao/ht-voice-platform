package com.htkeystone.agentmgmt.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * Tool 节点元数据。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "流程 Tool 元数据")
public class FlowToolVO {

    private String toolId;
    private String name;
    private String description;
    private String category;
}
