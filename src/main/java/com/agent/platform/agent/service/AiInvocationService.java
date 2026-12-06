package com.agent.platform.agent.service;

import com.agent.platform.model.domain.response.ModelResponse;

/**
 * 管理调用记录的额度预占、成功结算和失败释放。
 */
public interface AiInvocationService {

    /**
     * 结算预占点数，并保存模型归属与 Token 用量。
     */
    void recordUsage(Long invocationId, ModelResponse response);

    /**
     * 鉴权并预占点数，返回数据库生成的调用记录 ID
     */
    long reserve(String authorization, String capabilityCode, String idempotencyKey, String requestHash);


    /**
     * 标记调用失败并归还预占点数。
     */
    void fail(long invocationId, String errorCode);

}
