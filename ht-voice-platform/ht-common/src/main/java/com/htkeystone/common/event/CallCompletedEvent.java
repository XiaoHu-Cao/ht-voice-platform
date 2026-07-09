package com.htkeystone.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * 挂机完成事件 — 由 call-control 发布，post-agent-runtime 消费。

 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallCompletedEvent {

    private String callId;
    private String sessionId;
    private String traceId;
    private String tenantId;
    private String campaignId;
    private String caseId;
    private String agentConfigId;
    private Integer agentVersion;
    private String transcript;
    private String recordingUrl;
    private Integer durationSec;
    private String hangupReason;
    private Map<String, Object> realtimeTags;
    private Instant completedAt;
}
