package com.agent.platform.agent.service;

import com.agent.platform.model.domain.response.ModelResponse;

/**
 * 记录AI业务调用的模型用量
 */
public interface AiInvocationService {

    /**
     * 将模型响应中的用量关联到已创建的调用记录
     */
    void recordUsage(Long invocationId, ModelResponse response);
}
