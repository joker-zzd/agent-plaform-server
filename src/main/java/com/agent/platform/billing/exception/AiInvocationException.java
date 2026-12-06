package com.agent.platform.billing.exception;

import com.agent.platform.billing.enums.AiInvocationFailReasonEnum;
import lombok.Getter;

/**
 * 表达开放接口调用前置校验失败的原因。
 */
@Getter
public class AiInvocationException extends RuntimeException {

    private final AiInvocationFailReasonEnum reason;

    public AiInvocationException(AiInvocationFailReasonEnum reason, String message) {
        super(message);
        this.reason = reason;
    }

}
