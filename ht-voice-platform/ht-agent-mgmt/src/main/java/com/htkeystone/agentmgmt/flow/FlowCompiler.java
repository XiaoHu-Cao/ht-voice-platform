package com.htkeystone.agentmgmt.flow;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 将设计态 flow_def 编译为 biz-agent-runtime 可执行的 DAG 产物（P0）。
 *
 * @author Xiaohu
 */
@Component
public class FlowCompiler {

    /**
     * 编译流程 DSL。
     *
     * @param agentConfigId 智能体 ID
     * @param version       配置版本
     * @param flowDefinition 设计态 DSL
     * @return 编译产物
     */
    public Map<String, Object> compile(String agentConfigId, int version, Map<String, Object> flowDefinition) {
        List<Map<String, Object>> nodes = castNodeList(flowDefinition.get("nodes"));
        List<Map<String, String>> edges = castEdgeList(flowDefinition.get("edges"));

        Map<String, List<Map<String, String>>> outEdges = new LinkedHashMap<>();
        for (Map<String, String> edge : edges) {
            outEdges.computeIfAbsent(edge.get("from"), k -> new ArrayList<>()).add(edge);
        }

        Map<String, Object> compiledNodes = new LinkedHashMap<>();
        for (Map<String, Object> node : nodes) {
            String id = String.valueOf(node.get("id"));
            String type = String.valueOf(node.get("type"));
            Map<String, Object> compiled = new LinkedHashMap<>();
            compiled.put("type", type);
            compiled.put("label", node.get("label"));

            switch (type) {
                case "START", "END" -> {
                    List<Map<String, String>> nextEdges = outEdges.getOrDefault(id, List.of());
                    if (!nextEdges.isEmpty()) {
                        compiled.put("next", nextEdges.get(0).get("to"));
                    }
                }
                case "TOOL" -> {
                    compiled.put("toolId", node.get("toolId"));
                    compiled.put("params", node.get("params"));
                    List<Map<String, String>> nextEdges = outEdges.getOrDefault(id, List.of());
                    if (!nextEdges.isEmpty()) {
                        compiled.put("next", nextEdges.get(0).get("to"));
                    }
                }
                case "GATEWAY" -> {
                    List<Map<String, Object>> branches = castNodeList(node.get("branches"));
                    if (branches != null && !branches.isEmpty()) {
                        compiled.put("branches", branches);
                    } else {
                        // 从 edges 推导分支（按 label 顺序，最后一条作 default）
                        List<Map<String, String>> nextEdges = outEdges.getOrDefault(id, List.of());
                        List<Map<String, Object>> derived = new ArrayList<>();
                        for (int i = 0; i < nextEdges.size(); i++) {
                            Map<String, String> e = nextEdges.get(i);
                            if (i < nextEdges.size() - 1) {
                                derived.add(Map.of(
                                        "target", e.get("to"),
                                        "expr", "branch:" + e.getOrDefault("label", "b" + i)
                                ));
                            }
                        }
                        if (!derived.isEmpty()) {
                            compiled.put("branches", derived);
                            compiled.put("defaultNext", nextEdges.get(nextEdges.size() - 1).get("to"));
                        } else if (node.get("defaultTarget") != null) {
                            compiled.put("defaultNext", node.get("defaultTarget"));
                        }
                    }
                    if (node.get("defaultTarget") != null) {
                        compiled.put("defaultNext", node.get("defaultTarget"));
                    }
                }
                default -> compiled.put("raw", node);
            }
            compiledNodes.put(id, compiled);
        }

        String entryNodeId = nodes.stream()
                .filter(n -> "START".equals(String.valueOf(n.get("type"))))
                .map(n -> String.valueOf(n.get("id")))
                .findFirst()
                .orElse("start");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("schemaVersion", "1.0");
        result.put("workflowKey", flowDefinition.get("workflowKey"));
        result.put("agentConfigId", agentConfigId);
        result.put("version", version);
        result.put("entryNodeId", entryNodeId);
        result.put("nodes", compiledNodes);
        return result;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castNodeList(Object value) {
        if (value instanceof List<?> list) {
            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    result.add((Map<String, Object>) map);
                }
            }
            return result;
        }
        return List.of();
    }

    private List<Map<String, String>> castEdgeList(Object value) {
        if (value instanceof List<?> list) {
            List<Map<String, String>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    Map<String, String> edge = new HashMap<>();
                    edge.put("from", String.valueOf(map.get("from")));
                    edge.put("to", String.valueOf(map.get("to")));
                    if (map.get("label") != null) {
                        edge.put("label", String.valueOf(map.get("label")));
                    }
                    result.add(edge);
                }
            }
            return result;
        }
        return List.of();
    }
}
