package com.htkeystone.campaign.mapper;

import com.htkeystone.campaign.entity.CampaignCase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务-案件关联 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface CampaignCaseMapper {

    /**
     * 按任务 ID 和状态查询案件列表。
     *
     * @param campaignId 任务 ID
     * @param status     案件状态（可选，null 表示不限）
     * @return 案件列表
     */
    List<CampaignCase> selectByCampaignId(@Param("campaignId") String campaignId, @Param("status") String status);

    /**
     * 批量插入案件关联记录。
     *
     * @param cases 案件列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<CampaignCase> cases);

    /**
     * 更新案件呼叫状态及结果。
     *
     * @param id           记录 ID
     * @param status       新状态
     * @param callCount    累计呼叫次数
     * @param lastCallTime 最后呼叫时间
     * @param result       呼叫结果
     * @return 影响行数
     */
    int updateCallResult(
            @Param("id") String id,
            @Param("status") String status,
            @Param("callCount") int callCount,
            @Param("lastCallTime") LocalDateTime lastCallTime,
            @Param("result") String result);

    /**
     * 更新下次重呼时间。
     *
     * @param id             记录 ID
     * @param nextRetryTime  下次重呼时间
     * @return 影响行数
     */
    int updateRetryTime(@Param("id") String id, @Param("nextRetryTime") LocalDateTime nextRetryTime);

    /**
     * 统计任务下各状态案件数。
     *
     * @param campaignId 任务 ID
     * @return 包含 status 和 cnt 的 Map 列表
     */
    List<java.util.Map<String, Object>> countByStatus(@Param("campaignId") String campaignId);

    /**
     * 按 ID 查询单条案件关联。
     *
     * @param id 记录 ID
     * @return 案件实体
     */
    CampaignCase selectById(@Param("id") String id);

    /**
     * 删除任务下所有案件关联（物理删除）。
     *
     * @param campaignId 任务 ID
     * @return 影响行数
     */
    int deleteByCampaignId(@Param("campaignId") String campaignId);
}
