package com.agent.platform.billing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AiInvocationFailReasonEnum {

    INVALID_API_KEY("INVALID_API_KEY", "API Key 无效"),
    INVALID_IDEMPOTENCY_KEY("INVALID_IDEMPOTENCY_KEY", "幂等键无效"),
    CAPABILITY_UNAVAILABLE("CAPABILITY_UNAVAILABLE", "能力暂不可用"),
    INSUFFICIENT_QUOTA("INSUFFICIENT_QUOTA", "可用额度不足"),
    IDEMPOTENCY_CONFLICT("IDEMPOTENCY_CONFLICT", "幂等请求冲突"),
    INVOCATION_ALREADY_EXISTS("INVOCATION_ALREADY_EXISTS", "调用记录已存在");

    private final String code;
    private final String message;
}
