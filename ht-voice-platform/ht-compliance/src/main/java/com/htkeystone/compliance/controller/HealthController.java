package com.htkeystone.compliance.controller;

import com.htkeystone.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 合规引擎健康检查 API。
 * <p>
 * 提供服务存活状态查询端点，供负载均衡器或监控系统探测。
 *
 * @author Xiaohu
 */
@Tag(name = "健康检查", description = "服务存活状态探测")
@RestController
@RequestMapping("/api/v1/compliance")
public class HealthController {

    /**
     * 健康检查端点。
     *
     * @return 服务名称及状态
     */
    @Operation(summary = "健康检查", description = "探测 ht-compliance 服务是否存活")
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok(Map.of(
                "service", "ht-compliance",
                "status", "UP"
        ));
    }
}
