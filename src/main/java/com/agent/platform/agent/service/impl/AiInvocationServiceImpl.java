package com.agent.platform.agent.service.impl;

import com.agent.platform.agent.domain.AiInvocationDO;
import com.agent.platform.agent.repository.AiInvocationRepository;
import com.agent.platform.agent.service.AiInvocationService;
import com.agent.platform.model.domain.response.ModelResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

/** 将模型元数据和用量回填到已创建的调用记录。 */
@Service
@RequiredArgsConstructor
public class AiInvocationServiceImpl implements AiInvocationService {

    private final AiInvocationRepository aiInvocationRepository;


    /**
     * 保存模型归属、上游响应 ID 和 Token 用量。
     */
    @Override
    @Transactional
    public void recordUsage(Long invocationId, ModelResponse response) {
        AiInvocationDO invocationDO = aiInvocationRepository.findById(invocationId)
                .orElseThrow(() -> new IllegalStateException("调用记录不存在，ID=" + invocationId));

        invocationDO.setProviderCode(response.getProviderCode());
        invocationDO.setModelKey(response.getModelKey());
        invocationDO.setRequestedModelId(response.getRequestedModelId());
        invocationDO.setActualModelId(response.getActualModelId());
        invocationDO.setProviderResponseId(response.getProviderResponseId());

        invocationDO.setInputTokens(response.getInputTokens());
        invocationDO.setOutputTokens(response.getOutputTokens());
        invocationDO.setTotalTokens(response.getTotalToken());
        invocationDO.setUpdateTime(OffsetDateTime.now());

        aiInvocationRepository.save(invocationDO);
    }
}
