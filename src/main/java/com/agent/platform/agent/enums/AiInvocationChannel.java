package com.agent.platform.agent.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 调用入口类型，与 ai_invocation.channel 的数据库编码对应。
 */
@Getter
@AllArgsConstructor
public enum AiInvocationChannel {

    REST((short) 1),
    MCP((short) 2);

    private final short code;
}
