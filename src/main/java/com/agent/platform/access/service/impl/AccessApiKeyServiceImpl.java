package com.agent.platform.access.service.impl;

import com.agent.platform.access.constants.AccessApiKeyConstants;
import com.agent.platform.access.domain.AccessApiKeyDO;
import com.agent.platform.access.repository.AccessApiKeyRepository;
import com.agent.platform.access.service.AccessApiKeyService;
import com.agent.platform.shared.crypto.Sha256;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * 访问密钥服务实现
 */
@Service
@RequiredArgsConstructor
public class AccessApiKeyServiceImpl implements AccessApiKeyService {

    private final AccessApiKeyRepository accessApiKeyRepository;

    /**
     * 仅使用密钥摘要查询有效凭证，避免保存或输出原文。
     */
    @Override
    public Optional<AccessApiKeyDO> authenticate(String authorization) {
        if (authorization == null
                || authorization.length() > AccessApiKeyConstants.BEARER_PREFIX.length() + AccessApiKeyConstants.MAX_KEY_LENGTH
                || !authorization.regionMatches(true, 0, AccessApiKeyConstants.BEARER_PREFIX, 0, AccessApiKeyConstants.BEARER_PREFIX.length())) {
            return Optional.empty();
        }

        String key = authorization.substring(AccessApiKeyConstants.BEARER_PREFIX.length());
        if (key.isBlank() || key.chars().anyMatch(ch -> ch < '!' || ch > '~')) {
            return Optional.empty();
        }

        return accessApiKeyRepository.findActiveByKeyHash(Sha256.hex(key), OffsetDateTime.now());
    }
}
