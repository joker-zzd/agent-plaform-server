package com.agent.platform.access.service;

import com.agent.platform.access.domain.AccessApiKeyDO;

import java.util.Optional;

/**
 * 访问密钥服务
 */
public interface AccessApiKeyService {

    /**
     * 校验访问密钥
     */
    Optional<AccessApiKeyDO> authenticate(String authorization);
}
