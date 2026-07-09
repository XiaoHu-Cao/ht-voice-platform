package com.htkeystone.agentmgmt.mapper;

import com.htkeystone.agentmgmt.domain.AgentConfigEntity;
import com.htkeystone.agentmgmt.domain.enums.AgentStatus;
import com.htkeystone.agentmgmt.domain.enums.AgentType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 智能体配置 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface AgentConfigMapper {

    AgentConfigEntity selectByIdAndTenantId(@Param("id") String id, @Param("tenantId") String tenantId);

    long countSearch(
            @Param("tenantId") String tenantId,
            @Param("type") AgentType type,
            @Param("status") AgentStatus status,
            @Param("name") String name,
            @Param("includeDeprecated") boolean includeDeprecated);

    List<AgentConfigEntity> search(
            @Param("tenantId") String tenantId,
            @Param("type") AgentType type,
            @Param("status") AgentStatus status,
            @Param("name") String name,
            @Param("includeDeprecated") boolean includeDeprecated,
            @Param("offset") int offset,
            @Param("limit") int limit);

    int insert(AgentConfigEntity entity);

    int update(AgentConfigEntity entity);
}
