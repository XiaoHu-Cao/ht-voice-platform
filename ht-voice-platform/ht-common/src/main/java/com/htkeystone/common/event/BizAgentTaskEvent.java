package com.htkeystone.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 业务 Agent 任务请求 — workflow 触发 biz-agent-runtime。

 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizAgentTaskEvent {

    private String taskId;
    private String traceId;
    private String tenantId;
    private String agentConfigId;
    private Integer agentVersion;
    private String workflowKey;
    private Map<String, Object> input;
    private String callbackUrl;
}
