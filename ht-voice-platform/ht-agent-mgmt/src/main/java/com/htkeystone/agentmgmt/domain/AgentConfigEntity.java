package com.htkeystone.agentmgmt.domain;

import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 智能体配置，对应 agent_config 表。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentConfigEntity {

    private String id;
    private String tenantId;
    private String groupId;
    private String name;
    private AgentType type;
    private Integer version;
    private AgentStatus status;
    private Map<String, Object> modelConfig;
    private String systemPrompt;
    private Map<String, Object> flowDefinition;
    private Map<String, Object> compiledFlow;
    private List<String> toolIds;
    private List<String> knowledgeBaseIds;
    private Map<String, Object> voiceConfig;
    private List<Map<String, Object>> complianceRules;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
