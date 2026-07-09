package com.htkeystone.agentmgmt.service;

import com.htkeystone.agentmgmt.domain.AgentConfigEntity;
import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import com.htkeystone.agentmgmt.dto.AgentCreateRequest;
import com.htkeystone.agentmgmt.dto.AgentUpdateRequest;
import com.htkeystone.agentmgmt.dto.AgentVO;
import com.htkeystone.agentmgmt.mapper.AgentConfigMapper;
import com.htkeystone.common.exception.BusinessException;
import com.htkeystone.common.web.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * 智能体配置业务服务。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class AgentService {

    private final AgentConfigMapper agentConfigMapper;
    private final AgentGroupService agentGroupService;

    /**
     * 分页查询租户下智能体列表。
     */
    @Transactional(readOnly = true)
    public PageResult<AgentVO> listAgents(
            String tenantId,
            AgentType type,
            AgentStatus status,
            String name,
            boolean includeDeprecated,
            int page,
            int size) {
        String searchName = StringUtils.hasText(name) ? name : null;
        long total = agentConfigMapper.countSearch(tenantId, type, status, searchName, includeDeprecated);
        var items = agentConfigMapper.search(tenantId, type, status, searchName, includeDeprecated, page * size, size)
                .stream()
                .map(this::toVO)
                .toList();
        return PageResult.<AgentVO>builder()
                .items(items)
                .total(total)
                .page(page)
                .size(size)
                .build();
    }

    /**
     * 按 ID 查询单个智能体（租户隔离）。
     */
    @Transactional(readOnly = true)
    public AgentVO getAgent(String tenantId, String id) {
        return toVO(findByTenantAndId(tenantId, id));
    }

    /**
     * 创建智能体，初始版本为 1，默认状态 DRAFT。
     * 若未指定 groupId，则自动归入租户的默认分组。
     */
    @Transactional
    public AgentVO createAgent(String tenantId, AgentCreateRequest request) {
        String id = UUID.randomUUID().toString().replace("-", "");
        // 若未指定分组，使用默认分组
        String groupId = StringUtils.hasText(request.getGroupId())
                ? request.getGroupId()
                : agentGroupService.getDefaultGroupId(tenantId);

        AgentConfigEntity entity = AgentConfigEntity.builder()
                .id(id)
                .tenantId(tenantId)
                .groupId(groupId)
                .name(request.getName())
                .type(request.getType())
                .version(1)
                .status(request.getStatus() != null ? request.getStatus() : AgentStatus.DRAFT)
                .modelConfig(request.getModelConfig())
                .systemPrompt(request.getSystemPrompt())
                .flowDefinition(request.getFlowDefinition())
                .toolIds(request.getToolIds())
                .knowledgeBaseIds(request.getKnowledgeBaseIds())
                .voiceConfig(request.getVoiceConfig())
                .complianceRules(request.getComplianceRules())
                .description(request.getDescription())
                .build();
        agentConfigMapper.insert(entity);
        return toVO(entity);
    }

    /**
     * 更新智能体；配置变更时版本号 +1。
     */
    @Transactional
    public AgentVO updateAgent(String tenantId, String id, AgentUpdateRequest request) {
        AgentConfigEntity entity = findByTenantAndId(tenantId, id);

        if (StringUtils.hasText(request.getName())) {
            entity.setName(request.getName());
        }
        if (request.getType() != null) {
            entity.setType(request.getType());
        }
        if (StringUtils.hasText(request.getGroupId())) {
            entity.setGroupId(request.getGroupId());
        }
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }
        if (request.getModelConfig() != null) {
            entity.setModelConfig(request.getModelConfig());
        }
        if (request.getSystemPrompt() != null) {
            entity.setSystemPrompt(request.getSystemPrompt());
        }
        if (request.getFlowDefinition() != null) {
            entity.setFlowDefinition(request.getFlowDefinition());
        }
        if (request.getToolIds() != null) {
            entity.setToolIds(request.getToolIds());
        }
        if (request.getKnowledgeBaseIds() != null) {
            entity.setKnowledgeBaseIds(request.getKnowledgeBaseIds());
        }
        if (request.getVoiceConfig() != null) {
            entity.setVoiceConfig(request.getVoiceConfig());
        }
        if (request.getComplianceRules() != null) {
            entity.setComplianceRules(request.getComplianceRules());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }

        entity.setVersion(entity.getVersion() + 1);
        agentConfigMapper.update(entity);
        return toVO(entity);
    }

    /**
     * 软删除：标记为 DEPRECATED。
     */
    @Transactional
    public void deleteAgent(String tenantId, String id) {
        AgentConfigEntity entity = findByTenantAndId(tenantId, id);
        entity.setStatus(AgentStatus.DEPRECATED);
        entity.setVersion(entity.getVersion() + 1);
        agentConfigMapper.update(entity);
    }

    private AgentConfigEntity findByTenantAndId(String tenantId, String id) {
        AgentConfigEntity entity = agentConfigMapper.selectByIdAndTenantId(id, tenantId);
        if (entity == null) {
            throw new BusinessException(404, "智能体不存在: " + id);
        }
        return entity;
    }

    private AgentVO toVO(AgentConfigEntity entity) {
        return AgentVO.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .groupId(entity.getGroupId())
                .name(entity.getName())
                .type(entity.getType())
                .version(entity.getVersion())
                .status(entity.getStatus())
                .modelConfig(entity.getModelConfig())
                .systemPrompt(entity.getSystemPrompt())
                .flowDefinition(entity.getFlowDefinition())
                .toolIds(entity.getToolIds())
                .knowledgeBaseIds(entity.getKnowledgeBaseIds())
                .voiceConfig(entity.getVoiceConfig())
                .complianceRules(entity.getComplianceRules())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
