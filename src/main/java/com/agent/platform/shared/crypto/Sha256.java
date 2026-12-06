package com.agent.platform.shared.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 对平台 API Key 和幂等请求数据生成统一格式的 SHA-256 摘要。
 */
public final class Sha256 {

    private Sha256() {
    }

    /**
     * 以 UTF-8 进行 SHA-256 摘要，返回小写十六进制字符串
     */
    public static String hex(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("运行环境不支持 SHA-256", e);
        }
    }

}
