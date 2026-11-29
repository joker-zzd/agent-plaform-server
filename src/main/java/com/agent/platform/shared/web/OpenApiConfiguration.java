package com.agent.platform.shared.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 为平台的 REST 接口文档提供统一的元信息。
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

    /**
     * 注册 Swagger UI 和 OpenAPI 定义使用的文档标题、简介和版本。
     *
     * @return 平台 REST 接口的文档定义
     */
    @Bean
    public OpenAPI agentPlatformOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Agent Platform API")
                        .description("Agent 平台的 REST 接口文档")
                        .version("v1"));
    }
}
