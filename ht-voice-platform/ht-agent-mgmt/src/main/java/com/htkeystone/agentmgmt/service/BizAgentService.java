package com.htkeystone.agentmgmt.service;

import com.htkeystone.agentmgmt.dto.BizAgentChatResponse;
import com.htkeystone.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务智能体服务 - 对接 Python Agent Gateway。
 * <p>
 * 负责将前端聊天请求转发到 Python agent_gateway，
 * 并将智能体回复返回给前端。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BizAgentService {

    private final RestTemplate agentGatewayRestTemplate;

    @Value("${agent.gateway.url:http://localhost:9000}")
    private String gatewayUrl;

    /**
     * 发送聊天消息到业务智能体。
     * <p>
     * 转发到 Python agent_gateway {@code POST /v1/biz-agents/{agentId}/chat}，
     * 获取智能体回复内容。
     *
     * @param agentId   智能体 ID
     * @param message   用户消息内容
     * @param sessionId 会话 ID
     * @param tenantId  租户 ID
     * @param context   上下文信息（可选）
     * @return 智能体聊天响应
     * @throws BusinessException 当智能体服务不可用时抛出 503 异常
     */
    @SuppressWarnings("unchecked")
    public BizAgentChatResponse chat(String agentId, String message, String sessionId,
                                     String tenantId, Map<String, Object> context) {
        // 构建请求 URL
        String url = gatewayUrl + "/v1/biz-agents/" + agentId + "/chat";

        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("message", message);
        requestBody.put("sessionId", sessionId);
        requestBody.put("tenantId", tenantId);
        if (context != null) {
            requestBody.put("context", context);
        }

        log.info("转发聊天消息到 Python Agent Gateway: url={}, agentId={}, sessionId={}", url, agentId, sessionId);

        try {
            // 调用 Python Gateway
            ResponseEntity<Map> response = agentGatewayRestTemplate.postForEntity(url, requestBody, Map.class);
            Map<String, Object> body = response.getBody();

            if (body == null) {
                log.error("Python Agent Gateway 返回空响应: url={}", url);
                throw new BusinessException(503, "智能体服务返回空响应");
            }

            // 解析响应并构建 DTO
            return BizAgentChatResponse.builder()
                    .reply((String) body.get("reply"))
                    .toolCalls((List<Map<String, Object>>) body.getOrDefault("toolCalls", Collections.emptyList()))
                    .sessionId((String) body.getOrDefault("sessionId", sessionId))
                    .build();

        } catch (RestClientException e) {
            log.error("调用 Python Agent Gateway 失败: url={}, agentId={}", url, agentId, e);
            throw new BusinessException(503, "智能体服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 获取会话历史消息。
     * <p>
     * 转发到 Python agent_gateway {@code GET /v1/biz-agents/{agentId}/sessions/{sessionId}/messages}，
     * 获取历史消息列表。
     *
     * @param agentId   智能体 ID
     * @param sessionId 会话 ID
     * @return 历史消息列表
     * @throws BusinessException 当智能体服务不可用时抛出 503 异常
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getSessionHistory(String agentId, String sessionId) {
        String url = gatewayUrl + "/v1/biz-agents/" + agentId
                + "/sessions/" + sessionId + "/messages";

        log.info("获取会话历史: url={}, agentId={}, sessionId={}", url, agentId, sessionId);

        try {
            ResponseEntity<Map> response = agentGatewayRestTemplate.getForEntity(url, Map.class);
            Map<String, Object> body = response.getBody();

            if (body == null) {
                log.warn("Python Agent Gateway 返回空响应: url={}", url);
                return Collections.emptyList();
            }

            // 解析 messages 数组
            return (List<Map<String, Object>>) body.getOrDefault("messages", Collections.emptyList());

        } catch (RestClientException e) {
            log.error("获取会话历史失败: url={}", url, e);
            throw new BusinessException(503, "智能体服务暂时不可用");
        }
    }
}
