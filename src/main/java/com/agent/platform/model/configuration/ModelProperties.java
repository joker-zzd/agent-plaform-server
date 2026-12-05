package com.agent.platform.model.configuration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URL;
import java.time.Duration;
import java.util.Map;

@Data
@Validated
@ConfigurationProperties(prefix = "agent.platform.model")
public class ModelProperties {

    /**
     * 按供应商编号保存上游连接参数
     */
    @NotEmpty(message = "至少配置一个模型供应商")
    private Map<String, @NotNull(message = "模型供应商配置不能为空") @Valid Provider> providers;

    /**
     * 按平台模型编号保存路由规则
     */
    @NotEmpty(message = "至少配置一个模型路由")
    private Map<String, @NotNull(message = "模型路由配置不能为空") @Valid Model> models;

    /**
     * 保存一个供应商的连接配置
     */
    @Data
    public static class Provider {

        @NotNull(message = "模型连接URL不能为空")
        private URL baseUrl;

        /**
         * 从运行环境中读取供应商密钥
         */
        @NotBlank(message = "供应商密钥不能为空")
        @ToString.Exclude
        private String apiKey;

        @NotNull(message = "超时时间不能为空")
        private Duration timeout;
    }

    /**
     * 保存目标模型以及该模型的生成限制。
     */
    @Data
    public static class Model {

        @NotBlank(message = "模型供应商编号不能为空")
        private String provider;

        @NotBlank(message = "供应商模型 ID 不能为空")
        private String modelId;

        @Positive(message = "模型最大输出 Token 数必须大于 0")
        private int maxOutputTokens;

        private Boolean enableThinking;
    }
}
