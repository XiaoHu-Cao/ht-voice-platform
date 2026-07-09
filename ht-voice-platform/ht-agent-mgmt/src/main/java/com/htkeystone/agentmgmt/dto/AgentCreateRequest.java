package com.htkeystone.agentmgmt.dto;

import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 创建智能体请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "创建智能体请求")
public class AgentCreateRequest {

    @Schema(description = "智能体名称", example = "催收外呼智能体", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "名称不能为空")
    @Size(max = 128, message = "名称最长 128 字符")
    private String name;

    @Schema(description = "类型：VOICE/BUSINESS/POST_PROCESS", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "类型不能为空")
    private AgentType type;

    @Schema(description = "所属分组 ID，为空时归入默认分组")
    private String groupId;

    @Schema(description = "状态，默认 DRAFT")
    private AgentStatus status;

    @Schema(description = "模型配置 JSON")
    private Map<String, Object> modelConfig;

    @Schema(description = "System Prompt")
    private String systemPrompt;

    private Map<String, Object> flowDefinition;

    private List<String> toolIds;

    private List<String> knowledgeBaseIds;

    private Map<String, Object> voiceConfig;

    private List<Map<String, Object>> complianceRules;

    @Size(max = 512, message = "描述最长 512 字符")
    private String description;
}
