package com.htkeystone.campaign.mapper;

import com.htkeystone.campaign.entity.Campaign;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 外呼任务 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface CampaignMapper {

    /**
     * 按 ID 查询任务（不带租户过滤），供内部 Service 调用。
     *
     * @param id 任务 ID
     * @return 任务实体，不存在返回 null
     */
    Campaign selectById(@Param("id") String id);

    /**
     * 按 ID 和租户查询任务。
     *
     * @param id       任务 ID
     * @param tenantId 租户 ID
     * @return 任务实体，不存在返回 null
     */
    Campaign selectByIdAndTenantId(@Param("id") String id, @Param("tenantId") String tenantId);

    /**
     * 按状态查询租户任务列表。
     *
     * @param tenantId 租户 ID
     * @param status   任务状态，可为 null 表示不限
     * @return 任务列表
     */
    List<Campaign> selectByStatus(@Param("tenantId") String tenantId, @Param("status") String status);

    /**
     * 分页查询任务列表（支持名称模糊搜索）。
     *
     * @param tenantId 租户 ID
     * @param status   任务状态（可选）
     * @param name     名称关键字（可选）
     * @param offset   偏移量
     * @param limit    每页条数
     * @return 任务列表
     */
    List<Campaign> selectPage(
            @Param("tenantId") String tenantId,
            @Param("status") String status,
            @Param("name") String name,
            @Param("offset") int offset,
            @Param("limit") int limit);

    /**
     * 统计符合条件的任务总数。
     *
     * @param tenantId 租户 ID
     * @param status   任务状态（可选）
     * @param name     名称关键字（可选）
     * @return 总数
     */
    long countPage(
            @Param("tenantId") String tenantId,
            @Param("status") String status,
            @Param("name") String name);

    /**
     * 查询任务详情（含案件统计信息）。
     *
     * @param campaignId 任务 ID
     * @return 包含任务基本信息及 pending/success/failed 案件数的 Map
     */
    Map<String, Object> selectWithStatistics(@Param("campaignId") String campaignId);

    /**
     * 插入任务记录。
     *
     * @param campaign 任务实体
     * @return 影响行数
     */
    int insert(Campaign campaign);

    /**
     * 更新任务。
     *
     * @param campaign 任务实体
     * @return 影响行数
     */
    int update(Campaign campaign);

    /**
     * 删除任务（物理删除）。
     *
     * @param id       任务 ID
     * @param tenantId 租户 ID
     * @return 影响行数
     */
    int deleteByIdAndTenantId(@Param("id") String id, @Param("tenantId") String tenantId);

    /**
     * 更新任务统计字段（completed_cases / success_cases / total_cases）。
     *
     * @param campaign 任务实体（仅需 id 及统计字段）
     * @return 影响行数
     */
    int updateStatistics(Campaign campaign);
}
