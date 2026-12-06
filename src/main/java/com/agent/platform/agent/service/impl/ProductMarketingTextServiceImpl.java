package com.agent.platform.agent.service.impl;

import com.agent.platform.agent.constants.AiInvocationConstants;
import com.agent.platform.agent.constants.ProductMarketingTextConstants;
import com.agent.platform.agent.domain.request.ProductMarketingTextRequest;
import com.agent.platform.agent.domain.response.ProductMarketingTextResponse;
import com.agent.platform.agent.service.AiInvocationService;
import com.agent.platform.agent.service.ProductMarketingTextService;
import com.agent.platform.model.domain.request.ModelRequest;
import com.agent.platform.model.domain.response.ModelResponse;
import com.agent.platform.model.exception.ModelCallException;
import com.agent.platform.model.service.ModelService;
import com.agent.platform.shared.crypto.Sha256;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 编排扣点、模型调用和商品文案响应。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductMarketingTextServiceImpl implements ProductMarketingTextService {

    private final ModelService modelService;
    private final AiInvocationService aiInvocationService;

    /**
     * 先提交预占，再在事务外调用模型，最后提交结算。
     */
    @Override
    public ProductMarketingTextResponse generate(
            ProductMarketingTextRequest request, String authorization, String idempotencyKey) {
        ModelRequest modelRequest = toModelRequest(request);
        long invocationId = aiInvocationService.reserve(
                authorization, ProductMarketingTextConstants.CAPABILITY_CODE, idempotencyKey, hashRequest(request));

        ModelResponse modelResponse;
        try {
            modelResponse = modelService.generate(ProductMarketingTextConstants.MODEL_KEY, modelRequest);
        } catch (RuntimeException exception) {
            releaseOnModelFailure(invocationId, exception);
            throw exception;
        }

        try {
            aiInvocationService.recordUsage(invocationId, modelResponse);
        } catch (RuntimeException exception) {
            log.error("模型调用完成后结算失败，invocationId={}，异常类型={}",
                    invocationId, exception.getClass().getSimpleName());
            throw exception;
        }

        ProductMarketingTextResponse response = new ProductMarketingTextResponse();
        response.setContent(modelResponse.getContent());
        return response;
    }

    /**
     * 将固定规则和商品输入分别交给模型，供不同适配器复用。
     */
    private ModelRequest toModelRequest(ProductMarketingTextRequest request) {
        String sellingPoints = request.getSellingPoints().stream()
                .map(String::strip)
                .collect(Collectors.joining("\n- ", "- ", ""));

        ModelRequest modelRequest = new ModelRequest();
        modelRequest.setSystemPrompt(ProductMarketingTextConstants.SYSTEM_PROMPT);
        modelRequest.setUserPrompt("""
                商品名称：%s
                目标语言：%s
                已确认的商品卖点：
                %s
                """.formatted(request.getProductName().strip(), request.getTargetLanguage().strip(), sellingPoints));
        return modelRequest;
    }

    private String hashRequest(ProductMarketingTextRequest request) {
        // 给每个值加长度前缀，避免不同字段组合拼接成相同字符串。
        String canonical = Stream.concat(
                        Stream.of(request.getProductName(), request.getTargetLanguage()),
                        request.getSellingPoints().stream())
                .map(String::strip)
                .map(value -> value.length() + ":" + value)
                .collect(Collectors.joining());
        return Sha256.hex(canonical);
    }

    private void releaseOnModelFailure(long invocationId, RuntimeException failure) {
        String errorCode = failure instanceof ModelCallException modelFailure
                ? modelFailure.getReason().getCode() : AiInvocationConstants.MODEL_CALL_FAILED;
        try {
            aiInvocationService.fail(invocationId, errorCode);
        } catch (RuntimeException releaseFailure) {
            log.error("模型调用失败后释放额度失败，invocationId={}，异常类型={}",
                    invocationId, releaseFailure.getClass().getSimpleName());
            failure.addSuppressed(releaseFailure);
        }
    }
}
