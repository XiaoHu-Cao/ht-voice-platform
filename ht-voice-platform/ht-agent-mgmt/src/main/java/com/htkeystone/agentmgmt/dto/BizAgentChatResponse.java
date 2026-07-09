package com.htkeystone.agentmgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 业务智能体聊天响应 DTO。
 * <p>
 * 封装 Python agent_gateway 返回的智能体回复内容。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizAgentChatResponse {

    /** 智能体回复文本 */
    private String reply;

    /** Tool 调用记录列表 */
    private List<Map<String, Object>> toolCalls;

    /** 会话 ID */
    private String sessionId;
}
