package com.htkeystone.agentmgmt.mapper;

import com.htkeystone.common.entity.ToolCallLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * Tool 调用日志 Mapper（SQL 见 XML）。
 * <p>
 * 提供日志写入、按 traceId/agentId 查询及成功率统计等数据库操作。
 *
 * @author Xiaohu
 */
@Mapper
public interface ToolCallLogMapper {

    /**
     * 插入一条 Tool 调用日志。
     *
     * @param entity 日志实体
     * @return 影响行数
     */
    int insert(ToolCallLog entity);

    /**
     * 按全链路追踪 ID 查询调用链日志，按创建时间升序排列。
     *
     * @param traceId 追踪 ID
     * @return 日志列表
     */
    List<ToolCallLog> selectByTraceId(@Param("traceId") String traceId);

    /**
     * 查询指定智能体最近的调用日志。
     *
     * @param agentId 智能体 ID
     * @param limit   返回条数上限
     * @return 日志列表，按创建时间降序
     */
    List<ToolCallLog> selectRecentByAgentId(@Param("agentId") String agentId, @Param("limit") int limit);

    /**
     * 统计指定 Tool 在时间范围内的成功率。
     * <p>
     * 返回单个 Map，包含 total_count、success_count、success_rate 三个键。
     *
     * @param toolName  Tool 名称
     * @param startTime 起始时间（含）
     * @param endTime   结束时间（含）
     * @return 统计结果 Map
     */
    Map<String, Object> selectSuccessRate(@Param("toolName") String toolName,
                                          @Param("startTime") OffsetDateTime startTime,
                                          @Param("endTime") OffsetDateTime endTime);
}
