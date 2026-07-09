package com.htkeystone.agentmgmt.service;

import com.htkeystone.agentmgmt.dto.ToolCallSuccessRateVO;
import com.htkeystone.agentmgmt.mapper.ToolCallLogMapper;
import com.htkeystone.common.entity.ToolCallLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Tool 调用日志业务服务。
 * <p>
 * 封装 {@link ToolCallLogMapper} 操作，提供日志写入、查询及成功率统计能力。
 * 供 {@link com.htkeystone.agentmgmt.controller.ToolCallLogController} 调用。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolCallLogService {

    /** 默认查询最近调用条数上限 */
    private static final int DEFAULT_RECENT_LIMIT = 50;

    private final ToolCallLogMapper toolCallLogMapper;

    /**
     * 保存一条 Tool 调用日志。
     * <p>
     * 插入成功后数据库自动生成自增 ID 并回填至实体。
     *
     * @param logEntity 调用日志实体（不含 id）
     */
    @Transactional
    public void saveLog(ToolCallLog logEntity) {
        // 写入日志，JSONB 字段由 Mapper XML 通过 ::jsonb 强转写入
        toolCallLogMapper.insert(logEntity);
        log.info("Tool 调用日志已保存: traceId={}, toolName={}, status={}, cost={}ms",
                logEntity.getTraceId(), logEntity.getToolName(),
                logEntity.getStatus(), logEntity.getExecutionTimeMs());
    }

    /**
     * 按全链路追踪 ID 查询调用链日志。
     * <p>
     * 结果按创建时间升序排列，可还原完整调用链路。
     *
     * @param traceId 追踪 ID
     * @return 日志列表；若无记录返回空列表
     */
    @Transactional(readOnly = true)
    public List<ToolCallLog> getByTraceId(String traceId) {
        List<ToolCallLog> logs = toolCallLogMapper.selectByTraceId(traceId);
        log.debug("按 traceId 查询 Tool 调用日志: traceId={}, 共 {} 条", traceId, logs.size());
        return logs;
    }

    /**
     * 查询指定智能体最近的调用日志。
     *
     * @param agentId 智能体 ID
     * @param limit   返回条数上限；若为 null 则使用默认值 {@value #DEFAULT_RECENT_LIMIT}
     * @return 日志列表，按创建时间降序
     */
    @Transactional(readOnly = true)
    public List<ToolCallLog> getRecentByAgentId(String agentId, Integer limit) {
        int effectiveLimit = (limit != null && limit > 0) ? limit : DEFAULT_RECENT_LIMIT;
        List<ToolCallLog> logs = toolCallLogMapper.selectRecentByAgentId(agentId, effectiveLimit);
        log.debug("按 agentId 查询最近 Tool 调用日志: agentId={}, limit={}, 共 {} 条",
                agentId, effectiveLimit, logs.size());
        return logs;
    }

    /**
     * 统计指定 Tool 在最近 N 天内的成功率。
     * <p>
     * 时间范围为 [now - days, now]，结果包含总调用次数、成功次数及成功率百分比。
     *
     * @param toolName Tool 名称
     * @param days     统计天数；若为 null 则默认 7 天
     * @return 成功率统计结果
     */
    @Transactional(readOnly = true)
    public ToolCallSuccessRateVO getSuccessRate(String toolName, Integer days) {
        int effectiveDays = (days != null && days > 0) ? days : 7;
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime startTime = now.minus(effectiveDays, ChronoUnit.DAYS);

        Map<String, Object> raw = toolCallLogMapper.selectSuccessRate(toolName, startTime, now);

        // 若查询结果为空（无记录），返回零值统计
        if (raw == null || raw.isEmpty()) {
            log.info("Tool 成功率统计无数据: toolName={}, days={}", toolName, effectiveDays);
            return ToolCallSuccessRateVO.builder()
                    .toolName(toolName)
                    .totalCount(0L)
                    .successCount(0L)
                    .successRate(0.0)
                    .startTime(startTime.toString())
                    .endTime(now.toString())
                    .build();
        }

        // 将数据库返回的 Number 类型统一转为 Long / Double
        long totalCount = ((Number) raw.get("total_count")).longValue();
        long successCount = ((Number) raw.get("success_count")).longValue();
        double successRate = raw.get("success_rate") != null
                ? ((Number) raw.get("success_rate")).doubleValue()
                : 0.0;

        log.info("Tool 成功率统计: toolName={}, days={}, total={}, success={}, rate={}%",
                toolName, effectiveDays, totalCount, successCount, successRate);

        return ToolCallSuccessRateVO.builder()
                .toolName(toolName)
                .totalCount(totalCount)
                .successCount(successCount)
                .successRate(successRate)
                .startTime(startTime.toString())
                .endTime(now.toString())
                .build();
    }
}
