package com.agent.platform.model.service;

import com.agent.platform.model.domain.request.ModelRequest;
import com.agent.platform.model.domain.response.ModelResponse;

/**
 * 向业务功能提供统一的模型调用入口
 */
public interface ModelService {

    /**
     * 按平台模型编号选择供应商和实际模型
     */
    ModelResponse generate(String modelKey, ModelRequest request);
}
