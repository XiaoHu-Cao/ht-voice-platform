/**
 * @author Xiaohu
 */

package com.htkeystone.integration.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * 外部遗留系统适配器。
 * <p>
 * 封装对催收业务遗留系统的 HTTP 调用，提供统一的认证、重试和错误处理机制。
 * <ul>
 *     <li>认证方式：通过 {@code Authorization: Bearer {apiKey}} 请求头传递 API Key</li>
 *     <li>重试策略：指数退避，最多重试 {@code legacy.system.retry-count} 次</li>
 *     <li>超时时间：由 {@code legacy.system.timeout} 控制（秒）</li>
 * </ul>
 * <p>
 * 使用方式：注入本类后调用 {@link #get(String, Class)} 或 {@link #post(String, Object, Class)}，
 * 传入相对路径和期望的响应类型即可。
 *
 * @author Xiaohu
 */
@Slf4j
@Component
public class LegacySystemAdapter {

    /** 外部系统基础地址，例如 http://localhost:9999/api */
    @Value("${legacy.system.base-url}")
    private String baseUrl;

    /** 外部系统 API Key，用于构建 Bearer 认证头 */
    @Value("${legacy.system.api-key:}")
    private String apiKey;

    /** 最大重试次数，默认 3 次 */
    @Value("${legacy.system.retry-count:3}")
    private int retryCount;

    private final RestTemplate restTemplate;

    /**
     * 构造方法，初始化 RestTemplate。
     *
     * @param restTemplate Spring 注入的 RestTemplate 实例
     */
    public LegacySystemAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // ========================= 公开方法 =========================

    /**
     * 发送 GET 请求到外部系统。
     *
     * @param path         相对路径，例如 "/cases/123/details"
     * @param responseType 期望的响应类型
     * @param <T>          响应体泛型
     * @return 外部系统响应体，若请求失败则返回 null
     */
    public <T> T get(String path, Class<T> responseType) {
        String url = buildUrl(path);
        HttpHeaders headers = buildAuthHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        log.info("[LegacySystem] GET 请求：{}", url);
        return executeWithRetry(() -> restTemplate.exchange(url, HttpMethod.GET, entity, responseType).getBody(),
                "GET " + path);
    }

    /**
     * 发送 POST 请求到外部系统。
     *
     * @param path        相对路径，例如 "/cases/123/status"
     * @param requestBody 请求体对象，将被序列化为 JSON
     * @param responseType 期望的响应类型
     * @param <T>          响应体泛型
     * @return 外部系统响应体，若请求失败则返回 null
     */
    public <T> T post(String path, Object requestBody, Class<T> responseType) {
        String url = buildUrl(path);
        HttpHeaders headers = buildAuthHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers);

        log.info("[LegacySystem] POST 请求：{}", url);
        return executeWithRetry(() -> restTemplate.exchange(url, HttpMethod.POST, entity, responseType).getBody(),
                "POST " + path);
    }

    // ========================= 内部方法 =========================

    /**
     * 构建带认证信息的 HTTP 请求头。
     * <p>
     * 当 API Key 非空时，添加 {@code Authorization: Bearer {apiKey}} 头；
     * 否则仅返回包含 Accept 头的默认请求头。
     *
     * @return 包含认证信息的 HttpHeaders 实例
     */
    HttpHeaders buildAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        // 当配置了 API Key 时，添加 Bearer 认证头
        if (apiKey != null && !apiKey.isBlank()) {
            headers.setBearerAuth(apiKey);
            log.debug("[LegacySystem] 已附加 Bearer 认证头");
        } else {
            log.warn("[LegacySystem] API Key 未配置，请求将不携带认证信息");
        }
        return headers;
    }

    /**
     * 拼接完整请求 URL。
     *
     * @param path 相对路径
     * @return 完整 URL 字符串
     */
    private String buildUrl(String path) {
        // 去除 baseUrl 末尾和 path 开头的斜杠，避免双斜杠
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String p = path.startsWith("/") ? path : "/" + path;
        return base + p;
    }

    /**
     * 带指数退避的重试执行器。
     * <p>
     * 每次重试等待时间为 2^attempt 秒（1s → 2s → 4s），最多重试 {@link #retryCount} 次。
     * 所有重试均失败后返回 null，并记录错误日志。
     *
     * @param action      要执行的操作
     * @param description 操作描述，用于日志
     * @param <T>         返回值类型
     * @return 操作结果，全部失败返回 null
     */
    private <T> T executeWithRetry(RestAction<T> action, String description) {
        int maxAttempts = retryCount;

        for (int attempt = 0; attempt <= maxAttempts; attempt++) {
            try {
                return action.execute();
            } catch (RestClientException e) {
                // 最后一次重试仍失败，记录错误并返回 null
                if (attempt == maxAttempts) {
                    log.error("[LegacySystem] {} 请求失败，已重试 {} 次，放弃重试。错误：{}",
                            description, maxAttempts, e.getMessage(), e);
                    return null;
                }

                // 计算指数退避等待时间：2^attempt 秒
                long waitSeconds = (long) Math.pow(2, attempt);
                log.warn("[LegacySystem] {} 第 {} 次请求失败，{} 秒后重试。错误：{}",
                        description, attempt + 1, waitSeconds, e.getMessage());

                try {
                    Thread.sleep(waitSeconds * 1000);
                } catch (InterruptedException ie) {
                    // 线程被中断时恢复中断标志并终止重试
                    Thread.currentThread().interrupt();
                    log.error("[LegacySystem] 重试等待被中断，终止请求：{}", description);
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * 函数式接口，用于封装可重试的 RestTemplate 操作。
     *
     * @param <T> 操作返回值类型
     */
    @FunctionalInterface
    private interface RestAction<T> {
        /**
         * 执行 HTTP 操作。
         *
         * @return 操作结果
         * @throws RestClientException 请求异常
         */
        T execute() throws RestClientException;
    }
}
