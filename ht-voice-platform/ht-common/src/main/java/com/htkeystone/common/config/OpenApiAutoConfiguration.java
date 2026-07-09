package com.htkeystone.common.config;

import com.htkeystone.common.constant.ServiceConstants;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 全局 OpenAPI 3 文档配置（Knife4j 读取此 Bean 生成文档）。
 *
 * @author Xiaohu
 */
@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
public class OpenApiAutoConfiguration {

    private static final String SECURITY_BEARER = "BearerAuth";
    private static final String SECURITY_TENANT = "TenantId";

    /**
     * 统一 OpenAPI 元信息与安全方案定义。
     */
    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI htVoiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ht-voice-agent API")
                        .description("大模型语音智能体催收/外呼平台 REST API（OpenAPI 3.0）")
                        .version("v1")
                        .contact(new Contact().name("Xiaohu").email("dev@htvoice.local"))
                        .license(new License().name("Proprietary")))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_BEARER, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT 或 App Key"))
                        .addSecuritySchemes(SECURITY_TENANT, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name(ServiceConstants.HEADER_TENANT_ID)
                                .description("租户 ID，默认 default")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_TENANT))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_BEARER));
    }
}
