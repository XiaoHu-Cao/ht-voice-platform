package com.htkeystone.agentmgmt.dto;

import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 更新智能体请求（部分字段可选）。
 *
 * @author Xiaohu
 */
@Data
public class AgentUpdateRequest {

    @Size(max = 128, message = "名称最长 128 字符")
    private String name;

    private AgentType type;

    @Schema(description = "所属分组 ID")
    private String groupId;

    private AgentStatus status;

    private Map<String, Object> modelConfig;

    private String systemPrompt;

    private Map<String, Object> flowDefinition;

    private List<String> toolIds;

    private List<String> knowledgeBaseIds;

    private Map<String, Object> voiceConfig;

    private List<Map<String, Object>> complianceRules;

    @Size(max = 512, message = "描述最长 512 字符")
    private String description;
}
