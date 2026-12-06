package com.agent.platform.agent.constants;

/**
 * 开放接口调用记录使用的请求头和平台错误码。
 */
public final class AiInvocationConstants {

    public static final String PLATFORM_API_KEY_SECURITY_SCHEME = "platformApiKey";
    public static final String IDEMPOTENCY_KEY_HEADER = "Idempotency-Key";
    public static final int MAX_IDEMPOTENCY_KEY_LENGTH = 128;
    public static final String MODEL_CALL_FAILED = "MODEL_CALL_FAILED";

    private AiInvocationConstants() {
    }
}
