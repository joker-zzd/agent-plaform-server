package com.agent.platform.model.service.impl;

import com.agent.platform.model.enums.ModelFailReasonEnum;
import com.agent.platform.model.domain.request.ModelRequest;
import com.agent.platform.model.domain.response.ModelResponse;
import com.agent.platform.model.exception.ModelCallException;
import com.agent.platform.model.service.ModelService;
import com.agent.platform.model.service.gateway.ModelGateway;
import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * 根据平台模型编号选择已装配的调用网关
 */
@RequiredArgsConstructor
public class ModelServiceImpl implements ModelService {

    /**
     * 键为平台模型编号，由配置类在启动时装配
     */
    private final Map<String, ModelGateway> gateways;

    @Override
    public ModelResponse generate(String modelKey, ModelRequest request) {
        ModelGateway gateway = gateways.get(modelKey);
        if (gateway == null) {
            throw new ModelCallException(ModelFailReasonEnum.MODEL_NOT_CONFIGURED);
        }
        return gateway.generate(request);
    }
}
