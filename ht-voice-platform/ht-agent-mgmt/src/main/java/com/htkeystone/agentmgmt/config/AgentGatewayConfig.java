package com.htkeystone.agentmgmt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Agent Gateway 集成配置。
 * <p>
 * 提供用于调用 Python agent_gateway 的 {@link RestTemplate} Bean，
 * 连接超时与读取超时均从 {@code agent.gateway} 配置项读取。
 *
 * @author Xiaohu
 */
@Configuration
public class AgentGatewayConfig {

    /**
     * 创建用于调用 Python Agent Gateway 的 RestTemplate 实例。
     *
     * @param builder         Spring 自动注入的 RestTemplateBuilder
     * @param connectTimeout  连接超时（毫秒），来自 agent.gateway.connect-timeout
     * @param readTimeout     读取超时（毫秒），来自 agent.gateway.read-timeout
     * @return 配置完成的 RestTemplate 实例
     */
    @Bean
    public RestTemplate agentGatewayRestTemplate(
            RestTemplateBuilder builder,
            @Value("${agent.gateway.connect-timeout:5000}") int connectTimeout,
            @Value("${agent.gateway.read-timeout:60000}") int readTimeout) {
        return builder
                .connectTimeout(Duration.ofMillis(connectTimeout))
                .readTimeout(Duration.ofMillis(readTimeout))
                .build();
    }
}
