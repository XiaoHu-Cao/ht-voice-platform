package com.htkeystone.agentmgmt.service;

import com.htkeystone.agentmgmt.domain.AgentGroupEntity;
import com.htkeystone.agentmgmt.dto.AgentGroupCreateRequest;
import com.htkeystone.agentmgmt.dto.AgentGroupVO;
import com.htkeystone.agentmgmt.mapper.AgentGroupMapper;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

/**
 * 智能体分组业务服务。
 *
 * @author Xiaohu
 */
@Service
@RequiredArgsConstructor
public class AgentGroupService {

    private final AgentGroupMapper agentGroupMapper;

    /**
     * 查询租户下所有分组（按 sort_order 升序）。
     */
    @Transactional(readOnly = true)
    public List<AgentGroupVO> listGroups(String tenantId) {
        return agentGroupMapper.selectByTenantId(tenantId).stream()
                .map(this::toVO)
                .toList();
    }

    /**
     * 按 ID 查询单个分组。
     */
    @Transactional(readOnly = true)
    public AgentGroupVO getGroup(String tenantId, String id) {
        AgentGroupEntity entity = findByTenantAndId(tenantId, id);
        return toVO(entity);
    }

    /**
     * 创建新分组。
     */
    @Transactional
    public AgentGroupVO createGroup(String tenantId, AgentGroupCreateRequest request) {
        String id = UUID.randomUUID().toString().replace("-", "");
        int sortOrder = request.getSortOrder() != null ? request.getSortOrder() : 0;

        AgentGroupEntity entity = AgentGroupEntity.builder()
                .id(id)
                .tenantId(tenantId)
                .name(request.getName())
                .sortOrder(sortOrder)
                .isDefault(false)
                .build();
        agentGroupMapper.insert(entity);
        return toVO(entity);
    }

    /**
     * 更新分组名称与排序。
     */
    @Transactional
    public AgentGroupVO updateGroup(String tenantId, String id, AgentGroupCreateRequest request) {
        AgentGroupEntity entity = findByTenantAndId(tenantId, id);
        if (entity.getIsDefault()) {
            throw new BusinessException(400, "默认分组不可修改");
        }
        entity.setName(request.getName());
        if (request.getSortOrder() != null) {
            entity.setSortOrder(request.getSortOrder());
        }
        agentGroupMapper.update(entity);
        return toVO(entity);
    }

    /**
     * 删除分组（默认分组不可删除）。
     */
    @Transactional
    public void deleteGroup(String tenantId, String id) {
        AgentGroupEntity entity = findByTenantAndId(tenantId, id);
        if (entity.getIsDefault()) {
            throw new BusinessException(400, "默认分组不可删除");
        }
        agentGroupMapper.deleteByIdAndTenantId(id, tenantId);
    }

    /**
     * 获取租户的默认分组 ID，未找到时抛出异常。
     */
    @Transactional(readOnly = true)
    public String getDefaultGroupId(String tenantId) {
        AgentGroupEntity entity = agentGroupMapper.selectDefaultByTenantId(tenantId);
        if (entity == null) {
            throw new BusinessException(404, "默认分组不存在: tenant=" + tenantId);
        }
        return entity.getId();
    }

    private AgentGroupEntity findByTenantAndId(String tenantId, String id) {
        AgentGroupEntity entity = agentGroupMapper.selectByIdAndTenantId(id, tenantId);
        if (entity == null) {
            throw new BusinessException(404, "分组不存在: " + id);
        }
        return entity;
    }

    private AgentGroupVO toVO(AgentGroupEntity entity) {
        return AgentGroupVO.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .name(entity.getName())
                .sortOrder(entity.getSortOrder())
                .isDefault(entity.getIsDefault())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
