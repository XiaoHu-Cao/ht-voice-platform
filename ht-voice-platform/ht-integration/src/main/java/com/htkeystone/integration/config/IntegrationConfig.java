/**
 * @author Xiaohu
 */

package com.htkeystone.integration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * 外部系统集成配置。
 * <p>
 * 提供 {@link RestTemplate} Bean，用于调用外部遗留系统 HTTP API。
 * 连接超时和读取超时均从 {@code legacy.system.timeout} 读取（单位：秒）。
 *
 * @author Xiaohu
 */
@Configuration
public class IntegrationConfig {

    /**
     * 创建 RestTemplate 实例。
     * <p>
     * 使用 {@link RestTemplateBuilder} 构建，自动配置消息转换器，
     * 并设置连接/读取超时时间。
     *
     * @param builder Spring 自动注入的 RestTemplateBuilder
     * @param timeout 超时时间（秒），来自 legacy.system.timeout 配置
     * @return 配置完成的 RestTemplate 实例
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder,
                                     @Value("${legacy.system.timeout:30}") int timeout) {
        return builder
                .connectTimeout(Duration.ofSeconds(timeout))
                .readTimeout(Duration.ofSeconds(timeout))
                .build();
    }
}
