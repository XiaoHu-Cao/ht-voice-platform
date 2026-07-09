package com.htkeystone.compliance.mapper;

import com.htkeystone.compliance.entity.ComplianceRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 合规规则 Mapper（SQL 见 XML）。
 * <p>
 * 提供合规规则的 CRUD 及按租户+类型查询能力。
 *
 * @author Xiaohu
 */
@Mapper
public interface ComplianceRuleMapper {

    /**
     * 插入一条合规规则。
     *
     * @param rule 规则实体
     * @return 影响行数
     */
    int insert(ComplianceRule rule);

    /**
     * 更新合规规则。
     *
     * @param rule 规则实体（含 id）
     * @return 影响行数
     */
    int update(ComplianceRule rule);

    /**
     * 按 ID 删除合规规则。
     *
     * @param id 规则 ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 按 ID 查询单条规则。
     *
     * @param id 规则 ID
     * @return 规则实体；不存在返回 null
     */
    ComplianceRule selectById(@Param("id") Long id);

    /**
     * 按租户 + 规则类型查询已启用的规则列表。
     *
     * @param tenantId 租户 ID
     * @param ruleType 规则类型（可选，null 则查全部）
     * @return 规则列表
     */
    List<ComplianceRule> selectByTenantAndType(@Param("tenantId") String tenantId,
                                               @Param("ruleType") String ruleType);

    /**
     * 查询所有规则（分页用）。
     *
     * @param tenantId 租户 ID（可选）
     * @param offset   偏移量
     * @param limit    每页条数
     * @return 规则列表
     */
    List<ComplianceRule> selectAll(@Param("tenantId") String tenantId,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /**
     * 统计规则总数。
     *
     * @param tenantId 租户 ID（可选）
     * @return 总数
     */
    long countAll(@Param("tenantId") String tenantId);
}
