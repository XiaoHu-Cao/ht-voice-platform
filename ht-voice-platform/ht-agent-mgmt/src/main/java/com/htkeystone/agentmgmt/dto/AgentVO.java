package com.htkeystone.agentmgmt.dto;

import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 智能体对外 VO。
 *
 * @author Xiaohu
 */
@Data
@Builder
public class AgentVO {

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
    private List<String> toolIds;
    private List<String> knowledgeBaseIds;
    private Map<String, Object> voiceConfig;
    private List<Map<String, Object>> complianceRules;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
