package com.agent.platform.agent.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 调用记录状态，与 ai_invocation.status 的数据库编码对应。
 */
@Getter
@AllArgsConstructor
public enum AiInvocationStatus {

    PENDING((short) 0),
    RESERVED((short) 1),
    SUCCEEDED((short) 2),
    FAILED((short) 3);

    private final short code;
}
