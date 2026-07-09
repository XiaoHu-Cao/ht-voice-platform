package com.htkeystone.callcontrol.controller;

import com.htkeystone.common.web.ApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * 呼叫会话 API（P0 骨架）。

 * @author Xiaohu
 */
@RestController
@RequestMapping("/api/v1/calls")
public class CallController {

    @PostMapping("/dial")
    public ApiResponse<Map<String, Object>> dial(@RequestBody Map<String, Object> request) {
        String callId = UUID.randomUUID().toString();
        String sessionId = UUID.randomUUID().toString();
        return ApiResponse.ok(Map.of(
                "callId", callId,
                "sessionId", sessionId,
                "status", "DIALING",
                "request", request
        ));
    }

    @PostMapping("/{callId}/transfer")
    public ApiResponse<Map<String, Object>> transfer(
            @PathVariable String callId,
            @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(Map.of(
                "callId", callId,
                "status", "TRANSFER_TO_HUMAN",
                "request", request
        ));
    }

    @PostMapping("/{callId}/post-process-result")
    public ApiResponse<Map<String, Object>> postProcessResult(
            @PathVariable String callId,
            @RequestBody Map<String, Object> result) {
        return ApiResponse.ok(Map.of("callId", callId, "saved", true, "result", result));
    }
}
