package com.agent.platform.model.adapter.springai;

import com.agent.platform.model.enums.ModelFailReasonEnum;
import com.agent.platform.model.domain.request.ModelRequest;
import com.agent.platform.model.domain.response.ModelResponse;
import com.agent.platform.model.exception.ModelCallException;
import com.agent.platform.model.service.gateway.ModelGateway;
import com.openai.errors.OpenAIException;
import com.openai.errors.OpenAIServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.EmptyUsage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 通过 Spring AI 调用 OpenAI 兼容接口，并转换上游响应
 */
@Slf4j
@RequiredArgsConstructor
public class OpenAiCompatibleModelGateway implements ModelGateway {

    private final ChatClient chatClient;
    private final String providerCode;
    private final String modelKey;
    private final String modelId;
    private final Integer maxOutputTokens;

    /**
     * 空值表示采用该模型在供应商侧的默认行为
     */
    private final Boolean enableThinking;

    /**
     * 同步生成正文并提取供应商响应 ID 和 Token 用量
     */
    @Override
    public ModelResponse generate(ModelRequest request) {
        var options = OpenAiChatOptions.builder()
                .model(modelId)
                .maxTokens(maxOutputTokens);
        if (enableThinking != null) {
            options.extraBody(Map.of("enable_thinking", enableThinking));
        }
        ChatResponse response;

        try {
            response = chatClient.prompt()
                    .messages(new SystemMessage(request.getSystemPrompt()),
                            new UserMessage(request.getUserPrompt())
                    )
                    .options(options)
                    .call()
                    .chatResponse();
        } catch (OpenAIServiceException ex) {
            int status = ex.statusCode();
            log.warn("模型上游响应失败：model={},status={}", modelId, status);
            ModelFailReasonEnum reasonEnum = status == 429 || status >= 500
                    ? ModelFailReasonEnum.UPSTREAM_UNAVAILABLE
                    : ModelFailReasonEnum.UPSTREAM_ERROR;
            throw new ModelCallException(reasonEnum);
        } catch (OpenAIException ex) {
            log.warn("模型上游SDK处理失败，model={}，type={}", modelId, ex.getClass().getSimpleName());
            throw new ModelCallException(ModelFailReasonEnum.UPSTREAM_ERROR);
        }

        if (response == null || response.getResults().isEmpty()) {
            throw new ModelCallException(ModelFailReasonEnum.INVALID_RESPONSE);
        }
        Generation generation = response.getResult();
        assert generation != null;
        String content = generation.getOutput().getText();
        String finishReason = generation.getMetadata().getFinishReason();

        if (!StringUtils.hasText(content) || !"stop".equalsIgnoreCase(finishReason)) {
            throw new ModelCallException(ModelFailReasonEnum.INVALID_RESPONSE);
        }
        Usage usage = response.getMetadata().getUsage();

        boolean usageReported = !(usage instanceof EmptyUsage);
        String actualModelId = response.getMetadata().getModel();

        return new ModelResponse(
                content.strip(),
                response.getMetadata().getId(),
                usageReported ? usage.getPromptTokens() : null,
                usageReported ? usage.getCompletionTokens() : null,
                usageReported ? usage.getTotalTokens() : null,
                providerCode,
                modelKey,
                modelId,
                StringUtils.hasText(actualModelId) ? actualModelId : null);
    }
}
