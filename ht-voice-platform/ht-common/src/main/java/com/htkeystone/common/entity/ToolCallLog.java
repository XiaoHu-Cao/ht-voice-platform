package com.htkeystone.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * Tool 调用日志实体，对应 tool_call_logs 表。
 * <p>
 * 记录所有 Agent Tool 的执行情况，包括请求参数、响应数据、执行耗时及状态。
 * 由 Python tool-hub 在 Tool 执行后异步上报至 Java API。
 *
 * @author Xiaohu
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolCallLog {

    /** 自增主键 */
    private Long id;

    /** 全链路追踪 ID */
    private String traceId;

    /** 当前 Span ID，用于链路追踪 */
    private String spanId;

    /** 父 Span ID，用于链路追踪 */
    private String parentSpanId;

    /** 智能体 ID */
    private String agentId;

    /** 智能体名称 */
    private String agentName;

    /** 会话 ID */
    private String sessionId;

    /** 通话 ID */
    private String callId;

    /** Tool 名称，对应 registry.py 中注册的函数名 */
    private String toolName;

    /** Tool 分类，如 LLM、HTTP、DB、EXTERNAL 等 */
    private String toolCategory;

    /** 请求参数，JSON 字符串（JSONB） */
    private String requestParams;

    /** 响应数据，JSON 字符串（JSONB） */
    private String responseData;

    /** 执行状态：SUCCESS / ERROR / TIMEOUT */
    private String status;

    /** 错误信息，仅 status=ERROR 时有值 */
    private String errorMessage;

    /** 执行耗时（毫秒） */
    private Integer executionTimeMs;

    /** 租户 ID */
    private String tenantId;

    /** 调用方类型，如 AGENT、SYSTEM、USER */
    private String callerType;

    /** 调用方 IP 地址 */
    private String ipAddress;

    /** 记录创建时间 */
    private OffsetDateTime createdAt;
}
