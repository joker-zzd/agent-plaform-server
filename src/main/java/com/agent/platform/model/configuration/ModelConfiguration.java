package com.agent.platform.model.configuration;

import com.agent.platform.model.adapter.springai.OpenAiCompatibleModelGateway;
import com.agent.platform.model.service.ModelService;
import com.agent.platform.model.service.gateway.ModelGateway;
import com.agent.platform.model.service.impl.ModelServiceImpl;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * 创建供应商客户端，并为平台模型编号装配调用网关
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ModelProperties.class)
public class ModelConfiguration {

    /**
     * 按供应商复用客户端，并在启动时检查模型路由。
     */
    @Bean
    public ModelService modelService(ModelProperties properties) {
        Map<String, ChatClient> clients = new HashMap<>();
        Map<String, ModelGateway> gateways = new HashMap<>();

        properties.getModels().forEach((modelKey, model) -> {
            String providerKey = model.getProvider();
            ModelProperties.Provider provider = properties.getProviders().get(providerKey);
            if (provider
                    == null) {
                throw new IllegalStateException("模型引用了未配置的供应商：" + modelKey);
            }

            ChatClient client = clients.computeIfAbsent(
                    providerKey,
                    key -> createClient(key, provider, model.getModelId())
            );
            gateways.put(modelKey, new OpenAiCompatibleModelGateway(
                    client,
                    providerKey,
                    modelKey,
                    model.getModelId(),
                    model.getMaxOutputTokens(),
                    model.getEnableThinking()
            ));
        });
        return new ModelServiceImpl(Map.copyOf(gateways));
    }

    private ChatClient createClient(String providerKey, ModelProperties.Provider provider, String defaultModelId) {
        URL baseUrl = provider.getBaseUrl();
        if (!"https".equalsIgnoreCase(baseUrl.getProtocol()) || baseUrl.getHost().isBlank()) {
            throw new IllegalStateException("模型供应商必须配置有效的 HTTPS 地址：" + providerKey);
        }

        if (provider.getTimeout().isNegative() || provider.getTimeout().isZero()) {
            throw new IllegalStateException("模型调用超时必须大于零：" + providerKey);
        }

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(baseUrl.toString())
                        .apiKey(provider.getApiKey())
                        .model(defaultModelId)
                        .timeout(provider.getTimeout())
                        .maxRetries(0)  // 失败重试次数。
                        .build())
                .build();

        return ChatClient.builder(chatModel).build();
    }
}
