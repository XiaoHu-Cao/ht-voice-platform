package com.htkeystone.agentmgmt.controller;

import com.htkeystone.agentmgmt.dto.BizAgentChatResponse;
import com.htkeystone.agentmgmt.service.BizAgentService;
import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 业务智能体 REST API。
 * <p>
 * 作为前端 Vue 与 Python 业务智能体（BizAgent）之间的桥接层，提供：
 * <ul>
 *   <li>向智能体发送消息并获取回复（POST /{agentId}/chat）</li>
 *   <li>查询智能体会话历史（GET /{agentId}/sessions/{sessionId}/messages）</li>
 * </ul>
 * <p>
 * 通过 {@link BizAgentService} 对接 Python Agent Gateway（agent_gateway）。
 * 文档：Knife4j {@code /doc.html}，OpenAPI JSON {@code /v3/api-docs}。
 *
 * @author Xiaohu
 */
@Slf4j
@Tag(name = "业务智能体", description = "业务智能体消息发送与会话历史查询")
@RestController
@RequestMapping("/api/v1/agent-mgmt/biz-agents")
@RequiredArgsConstructor
public class BizAgentController {

    private final BizAgentService bizAgentService;

    /**
     * 发送消息到智能体。
     * <p>
     * 接收用户消息，转发至 Python Agent Gateway 进行处理，
     * 返回智能体回复内容、Tool 调用记录及会话 ID。
     *
     * @param agentId 智能体 ID
     * @param request 聊天请求体（包含消息、会话 ID、租户 ID、上下文）
     * @return 智能体响应，包含 reply、toolCalls、sessionId
     */
    @Operation(
            summary = "发送消息到智能体",
            description = "将用户消息转发至业务智能体，获取回复及 Tool 调用记录"
    )
    @PostMapping("/{agentId}/chat")
    public ApiResponse<BizAgentChatResponse> sendMessage(
            @Parameter(description = "智能体 ID", required = true) @PathVariable String agentId,
            @RequestBody ChatRequest request) {

        log.info("收到智能体聊天请求：agentId={}, sessionId={}, message={}",
                agentId, request.getSessionId(), request.getMessage());

        // 调用 Python Agent Gateway 获取真实回复
        BizAgentChatResponse response = bizAgentService.chat(
                agentId,
                request.getMessage(),
                request.getSessionId(),
                request.getTenantId(),
                request.getContext()
        );

        return ApiResponse.ok(response);
    }

    /**
     * 查询智能体会话历史。
     * <p>
     * 根据智能体 ID 和会话 ID 查询历史消息列表，
     * 每条消息包含角色（user/assistant）、内容及时间戳。
     *
     * @param agentId   智能体 ID
     * @param sessionId 会话 ID
     * @return 历史消息列表，每条包含 role、content、timestamp
     */
    @Operation(
            summary = "查询会话历史",
            description = "根据智能体 ID 和会话 ID 查询历史消息列表"
    )
    @GetMapping("/{agentId}/sessions/{sessionId}/messages")
    public ApiResponse<List<Map<String, Object>>> getSessionHistory(
            @Parameter(description = "智能体 ID", required = true) @PathVariable String agentId,
            @Parameter(description = "会话 ID", required = true) @PathVariable String sessionId) {

        log.info("查询会话历史：agentId={}, sessionId={}", agentId, sessionId);

        // 调用 Python Agent Gateway 获取会话历史
        List<Map<String, Object>> messages = bizAgentService.getSessionHistory(agentId, sessionId);

        return ApiResponse.ok(messages);
    }

    /**
     * 聊天请求 DTO。
     * <p>
     * 封装前端发送至智能体的聊天请求参数。
     */
    @Data
    @Schema(description = "聊天请求参数")
    public static class ChatRequest {

        /** 用户消息内容 */
        @Schema(description = "用户消息内容", required = true, example = "请帮我查询当前逾期情况")
        private String message;

        /** 会话 ID，用于关联同一轮对话 */
        @Schema(description = "会话 ID", required = true, example = "sess_001")
        private String sessionId;

        /** 租户 ID，用于多租户隔离（可选） */
        @Schema(description = "租户 ID（可选）", example = "tenant_001")
        private String tenantId;

        /** 上下文信息，可携带额外业务参数（可选） */
        @Schema(description = "上下文信息（可选）")
        private Map<String, Object> context;
    }
}
