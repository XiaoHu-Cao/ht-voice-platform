package com.htkeystone.agentmgmt.flow;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 业务智能体流程 DSL 校验（P0：结构、连通性、Tool 白名单）。
 *
 * @author Xiaohu
 */
@Component
public class FlowValidator {

    private static final String SCHEMA_VERSION = "1.0";

    /**
     * 校验流程 DSL，返回错误列表（空表示通过）。
     */
    public List<String> validate(Map<String, Object> flowDefinition) {
        List<String> errors = new ArrayList<>();
        if (flowDefinition == null || flowDefinition.isEmpty()) {
            errors.add("flowDefinition 不能为空");
            return errors;
        }

        Object schemaVersion = flowDefinition.get("schemaVersion");
        if (!SCHEMA_VERSION.equals(String.valueOf(schemaVersion))) {
            errors.add("schemaVersion 必须为 1.0");
        }

        String workflowKey = asString(flowDefinition.get("workflowKey"));
        if (workflowKey == null || !workflowKey.matches("^[a-z][a-z0-9_]*$")) {
            errors.add("workflowKey 必填，且须为小写下划线格式");
        }

        if (asString(flowDefinition.get("name")) == null) {
            errors.add("name 不能为空");
        }

        List<Map<String, Object>> nodes = castList(flowDefinition.get("nodes"));
        List<Map<String, String>> edges = castEdgeList(flowDefinition.get("edges"));
        if (nodes == null || nodes.isEmpty()) {
            errors.add("nodes 不能为空");
            return errors;
        }
        if (edges == null) {
            errors.add("edges 不能为空");
            return errors;
        }

        Map<String, Map<String, Object>> nodeMap = new HashMap<>();
        int startCount = 0;
        int endCount = 0;

        for (Map<String, Object> node : nodes) {
            String id = asString(node.get("id"));
            String type = asString(node.get("type"));
            if (id == null || id.isBlank()) {
                errors.add("存在缺少 id 的节点");
                continue;
            }
            if (nodeMap.containsKey(id)) {
                errors.add("节点 id 重复: " + id);
            }
            nodeMap.put(id, node);

            if ("START".equals(type)) {
                startCount++;
            } else if ("END".equals(type)) {
                endCount++;
            } else if ("TOOL".equals(type)) {
                String toolId = asString(node.get("toolId"));
                if (toolId == null) {
                    errors.add("TOOL 节点缺少 toolId: " + id);
                } else if (!FlowToolCatalog.isAllowedTool(toolId)) {
                    errors.add("未注册的 Tool: " + toolId + " (节点 " + id + ")");
                }
            } else if ("GATEWAY".equals(type)) {
                // GATEWAY 可通过 branches + defaultTarget 或 edges 表达
            } else if (type == null) {
                errors.add("节点缺少 type: " + id);
            } else {
                errors.add("不支持的节点类型: " + type + " (节点 " + id + ")");
            }
        }

        if (startCount != 1) {
            errors.add("必须有且仅有一个 START 节点，当前: " + startCount);
        }
        if (endCount < 1) {
            errors.add("至少需要一个 END 节点");
        }

        for (Map<String, String> edge : edges) {
            String from = edge.get("from");
            String to = edge.get("to");
            if (from == null || to == null) {
                errors.add("edge 缺少 from/to");
                continue;
            }
            if (!nodeMap.containsKey(from)) {
                errors.add("edge.from 不存在: " + from);
            }
            if (!nodeMap.containsKey(to)) {
                errors.add("edge.to 不存在: " + to);
            }
        }

        // 从 START 可达 END
        String startId = nodes.stream()
                .filter(n -> "START".equals(asString(n.get("type"))))
                .map(n -> asString(n.get("id")))
                .findFirst()
                .orElse(null);
        if (startId != null) {
            Set<String> reachable = reachableFrom(startId, edges);
            boolean endReachable = nodes.stream()
                    .filter(n -> "END".equals(asString(n.get("type"))))
                    .map(n -> asString(n.get("id")))
                    .anyMatch(reachable::contains);
            if (!endReachable) {
                errors.add("从 START 无法到达 END，请检查连线");
            }
        }

        return errors;
    }

    private Set<String> reachableFrom(String startId, List<Map<String, String>> edges) {
        Map<String, List<String>> adj = new HashMap<>();
        for (Map<String, String> edge : edges) {
            adj.computeIfAbsent(edge.get("from"), k -> new ArrayList<>()).add(edge.get("to"));
        }
        Set<String> visited = new HashSet<>();
        List<String> queue = new ArrayList<>();
        queue.add(startId);
        while (!queue.isEmpty()) {
            String current = queue.remove(0);
            if (!visited.add(current)) {
                continue;
            }
            for (String next : adj.getOrDefault(current, List.of())) {
                if (!visited.contains(next)) {
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castList(Object value) {
        if (value instanceof List<?> list) {
            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    result.add((Map<String, Object>) map);
                }
            }
            return result;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> castEdgeList(Object value) {
        if (value instanceof List<?> list) {
            List<Map<String, String>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    Map<String, String> edge = new HashMap<>();
                    edge.put("from", asString(map.get("from")));
                    edge.put("to", asString(map.get("to")));
                    if (map.get("label") != null) {
                        edge.put("label", asString(map.get("label")));
                    }
                    result.add(edge);
                }
            }
            return result;
        }
        return null;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
