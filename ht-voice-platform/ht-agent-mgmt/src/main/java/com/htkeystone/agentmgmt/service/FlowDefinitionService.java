package com.htkeystone.agentmgmt.service;

import com.htkeystone.agentmgmt.domain.AgentConfigEntity;
import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import com.htkeystone.agentmgmt.dto.flow.CompiledFlowVO;
import com.htkeystone.agentmgmt.dto.flow.FlowDefinitionVO;
import com.htkeystone.agentmgmt.dto.flow.FlowSaveRequest;
import com.htkeystone.agentmgmt.dto.flow.FlowToolVO;
import com.htkeystone.agentmgmt.dto.flow.FlowValidationResultVO;
import com.htkeystone.agentmgmt.flow.FlowCompiler;
import com.htkeystone.agentmgmt.flow.FlowToolCatalog;
import com.htkeystone.agentmgmt.flow.FlowValidator;
import com.htkeystone.agentmgmt.mapper.AgentConfigMapper;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 业务智能体流程设计服务（P0：失联修复模板 + 编译发布）。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class FlowDefinitionService {

    private final AgentConfigMapper agentConfigMapper;
    private final FlowValidator flowValidator;
    private final FlowCompiler flowCompiler;

    @Transactional(readOnly = true)
    public FlowDefinitionVO getFlow(String tenantId, String agentId) {
        AgentConfigEntity entity = requireBusinessAgent(tenantId, agentId);
        return toFlowVO(entity);
    }

    @Transactional
    public FlowDefinitionVO saveFlow(String tenantId, String agentId, FlowSaveRequest request) {
        AgentConfigEntity entity = requireBusinessAgent(tenantId, agentId);
        List<String> errors = flowValidator.validate(request.getFlowDefinition());
        if (!errors.isEmpty()) {
            throw new BusinessException(400, String.join("; ", errors));
        }
        entity.setFlowDefinition(request.getFlowDefinition());
        entity.setCompiledFlow(null);
        entity.setStatus(AgentStatus.DRAFT);
        entity.setVersion(entity.getVersion() + 1);
        agentConfigMapper.update(entity);
        return toFlowVO(entity);
    }

    @Transactional(readOnly = true)
    public FlowValidationResultVO validateFlow(String tenantId, String agentId, Map<String, Object> flowDefinition) {
        AgentConfigEntity entity = requireBusinessAgent(tenantId, agentId);
        Map<String, Object> def = flowDefinition != null ? flowDefinition : entity.getFlowDefinition();
        List<String> errors = flowValidator.validate(def);
        if (!errors.isEmpty()) {
            return FlowValidationResultVO.builder().valid(false).errors(errors).build();
        }
        Map<String, Object> preview = flowCompiler.compile(agentId, entity.getVersion(), def);
        return FlowValidationResultVO.builder()
                .valid(true)
                .errors(List.of())
                .compiledPreview(preview)
                .build();
    }

    @Transactional
    public CompiledFlowVO publishFlow(String tenantId, String agentId) {
        AgentConfigEntity entity = requireBusinessAgent(tenantId, agentId);
        Map<String, Object> def = entity.getFlowDefinition();
        if (def == null || def.isEmpty()) {
            throw new BusinessException(400, "请先保存流程设计");
        }
        List<String> errors = flowValidator.validate(def);
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "流程校验未通过: " + String.join("; ", errors));
        }
        int newVersion = entity.getVersion() + 1;
        Map<String, Object> compiled = flowCompiler.compile(agentId, newVersion, def);
        entity.setCompiledFlow(compiled);
        entity.setStatus(AgentStatus.ACTIVE);
        entity.setVersion(newVersion);
        agentConfigMapper.update(entity);
        return CompiledFlowVO.builder()
                .agentConfigId(agentId)
                .version(newVersion)
                .workflowKey(String.valueOf(def.get("workflowKey")))
                .compiledFlow(compiled)
                .build();
    }

    @Transactional(readOnly = true)
    public CompiledFlowVO getCompiledFlow(String tenantId, String agentId) {
        AgentConfigEntity entity = requireBusinessAgent(tenantId, agentId);
        if (entity.getCompiledFlow() == null || entity.getCompiledFlow().isEmpty()) {
            throw new BusinessException(404, "流程尚未发布，请先 publish");
        }
        return CompiledFlowVO.builder()
                .agentConfigId(agentId)
                .version(entity.getVersion())
                .workflowKey(entity.getCompiledFlow() != null
                        ? String.valueOf(entity.getCompiledFlow().get("workflowKey"))
                        : (entity.getFlowDefinition() != null
                            ? String.valueOf(entity.getFlowDefinition().get("workflowKey"))
                            : null))
                .compiledFlow(entity.getCompiledFlow())
                .build();
    }

    @Transactional(readOnly = true)
    public List<FlowToolVO> listTools() {
        return FlowToolCatalog.listTools().stream()
                .map(t -> FlowToolVO.builder()
                        .toolId(t.toolId())
                        .name(t.name())
                        .description(t.description())
                        .category(t.category())
                        .build())
                .toList();
    }

    public Map<String, Object> getLostContactRepairTemplate() {
        return FlowToolCatalog.lostContactRepairTemplate();
    }

    private AgentConfigEntity requireBusinessAgent(String tenantId, String agentId) {
        AgentConfigEntity entity = agentConfigMapper.selectByIdAndTenantId(agentId, tenantId);
        if (entity == null) {
            throw new BusinessException(404, "智能体不存在: " + agentId);
        }
        if (entity.getType() != AgentType.BUSINESS) {
            throw new BusinessException(400, "仅 BUSINESS 类型智能体支持流程设计");
        }
        return entity;
    }

    private FlowDefinitionVO toFlowVO(AgentConfigEntity entity) {
        return FlowDefinitionVO.builder()
                .agentId(entity.getId())
                .agentName(entity.getName())
                .agentVersion(entity.getVersion())
                .agentStatus(entity.getStatus().name())
                .flowDefinition(entity.getFlowDefinition())
                .published(entity.getCompiledFlow() != null && !entity.getCompiledFlow().isEmpty())
                .build();
    }
}
