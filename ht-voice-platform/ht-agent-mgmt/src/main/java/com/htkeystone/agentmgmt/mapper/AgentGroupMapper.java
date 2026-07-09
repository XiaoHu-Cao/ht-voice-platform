package com.htkeystone.agentmgmt.mapper;

import com.htkeystone.agentmgmt.domain.AgentGroupEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 智能体分组 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface AgentGroupMapper {

    /**
     * 按租户查询所有分组，按 sort_order 升序。
     */
    List<AgentGroupEntity> selectByTenantId(@Param("tenantId") String tenantId);

    /**
     * 按 ID 和租户查询单个分组。
     */
    AgentGroupEntity selectByIdAndTenantId(@Param("id") String id, @Param("tenantId") String tenantId);

    /**
     * 查询租户下的默认分组。
     */
    AgentGroupEntity selectDefaultByTenantId(@Param("tenantId") String tenantId);

    /**
     * 插入新分组。
     */
    int insert(AgentGroupEntity entity);

    /**
     * 更新分组名称与排序。
     */
    int update(AgentGroupEntity entity);

    /**
     * 删除分组（软删除：实际业务中可改为标记删除）。
     */
    int deleteByIdAndTenantId(@Param("id") String id, @Param("tenantId") String tenantId);
}
