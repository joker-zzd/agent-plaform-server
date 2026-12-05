package com.agent.platform.model.service.gateway;

import com.agent.platform.model.domain.request.ModelRequest;
import com.agent.platform.model.domain.response.ModelResponse;

/**
 * 定义服务层调用一个已配置模型的契约
 */
public interface ModelGateway {

    /**
     * 执行模型调用并返回平台统一的结果。
     */
    ModelResponse generate(ModelRequest request);
}
