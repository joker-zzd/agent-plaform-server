package com.agent.platform.agent.repository;

import com.agent.platform.agent.domain.AiInvocationDO;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AiInvocationRepository extends CrudRepository<AiInvocationDO, Long> {

    /**
     * 查找同一用户、同一能力下已经登记的请求。
     */
    Optional<AiInvocationDO> findByUserIdAndCapabilityIdAndIdempotencyKey(
            Long userId, Long capabilityId, String idempotencyKey);
}
