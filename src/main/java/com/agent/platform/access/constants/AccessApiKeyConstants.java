package com.agent.platform.access.constants;

/**
 * 平台 API Key 的请求头格式和长度限制。
 */
public final class AccessApiKeyConstants {

    public static final String BEARER_PREFIX = "Bearer ";
    public static final int MAX_KEY_LENGTH = 256;

    private AccessApiKeyConstants() {
    }
}
