package com.htkeystone.agentmgmt.flow;

import java.util.List;
import java.util.Map;

/**
 * P0 业务 Tool 节点白名单（映射 tool-hub → Java API）。
 *
 * @author Xiaohu
 */
public final class FlowToolCatalog {

    private FlowToolCatalog() {
    }

    public record FlowToolMeta(
            String toolId,
            String name,
            String description,
            String category) {
    }

    public static List<FlowToolMeta> listTools() {
        return List.of(
                new FlowToolMeta("query_debt_info", "查询案件欠款", "读取案件欠款与基础画像", "案件"),
                new FlowToolMeta("query_contact_history", "查询触达历史", "读取案件历史外呼/短信记录", "案件"),
                new FlowToolMeta("enrichment_phone", "号码 Enrichment", "三方号码 enrichment，输出 confidence", "获客"),
                new FlowToolMeta("create_outbound_task", "创建外呼任务", "创建 AI 外呼任务（经 campaign + 合规）", "外呼"),
                new FlowToolMeta("send_sms", "发送短信", "发送通知短信", "通知"),
                new FlowToolMeta("update_case_status", "更新案件状态", "回写案件跟进状态", "案件")
        );
    }

    public static boolean isAllowedTool(String toolId) {
        return listTools().stream().anyMatch(t -> t.toolId().equals(toolId));
    }

    /**
     * 失联修复 P0 模板（设计态 DSL）。
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> lostContactRepairTemplate() {
        return Map.of(
                "schemaVersion", "1.0",
                "workflowKey", "lost_contact_repair",
                "name", "失联修复流程",
                "description", "公海失联案件：查触达历史 → enrichment → 高置信外呼 / 低置信短信",
                "variables", List.of(
                        Map.of("name", "caseId", "type", "string", "required", true, "source", "input")
                ),
                "nodes", List.of(
                        node("start", "START", "开始", 60, 120, null, null, null, null),
                        node("n_history", "TOOL", "查询触达历史", 280, 120, "query_contact_history",
                                Map.of("caseId", "{{input.caseId}}"), null, null),
                        node("n_enrich", "TOOL", "号码 Enrichment", 500, 120, "enrichment_phone",
                                Map.of("caseId", "{{input.caseId}}"), null, null),
                        node("gw_confidence", "GATEWAY", "置信度分支", 720, 120, null, null,
                                List.of(
                                        Map.of("target", "n_outbound", "expr", "lastResult.confidence >= 0.7")
                                ),
                                "n_sms"),
                        node("n_outbound", "TOOL", "创建外呼任务", 940, 60, "create_outbound_task",
                                Map.of(
                                        "caseIds", List.of("{{input.caseId}}"),
                                        "agentConfigId", "{{context.voiceAgentId}}"
                                ), null, null),
                        node("n_sms", "TOOL", "发送短信", 940, 180, "send_sms",
                                Map.of("caseId", "{{input.caseId}}", "templateCode", "LOST_CONTACT_NUDGE"),
                                null, null),
                        node("n_update", "TOOL", "更新案件状态", 1160, 120, "update_case_status",
                                Map.of("caseId", "{{input.caseId}}", "status", "FOLLOW_UP"), null, null),
                        node("end", "END", "结束", 1380, 120, null, null, null, null)
                ),
                "edges", List.of(
                        edge("start", "n_history"),
                        edge("n_history", "n_enrich"),
                        edge("n_enrich", "gw_confidence"),
                        edge("gw_confidence", "n_outbound", "高置信"),
                        edge("gw_confidence", "n_sms", "低置信"),
                        edge("n_outbound", "n_update"),
                        edge("n_sms", "n_update"),
                        edge("n_update", "end")
                )
        );
    }

    private static Map<String, Object> node(
            String id,
            String type,
            String label,
            int x,
            int y,
            String toolId,
            Map<String, Object> params,
            List<Map<String, String>> branches,
            String defaultTarget) {
        var map = new java.util.LinkedHashMap<String, Object>();
        map.put("id", id);
        map.put("type", type);
        map.put("label", label);
        map.put("position", Map.of("x", x, "y", y));
        if (toolId != null) {
            map.put("toolId", toolId);
        }
        if (params != null) {
            map.put("params", params);
        }
        if (branches != null) {
            map.put("branches", branches);
        }
        if (defaultTarget != null) {
            map.put("defaultTarget", defaultTarget);
        }
        return map;
    }

    private static Map<String, String> edge(String from, String to) {
        return Map.of("from", from, "to", to);
    }

    private static Map<String, String> edge(String from, String to, String label) {
        return Map.of("from", from, "to", to, "label", label);
    }
}
