package com.agent.platform.access.repository;

import com.agent.platform.access.domain.AccessApiKeyDO;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * 查询开放接口可用的 API 密钥及其所属用户
 */
public interface AccessApiKeyRepository extends Repository<AccessApiKeyDO, Long> {

    /**
     * 同时校验密钥有效期、撤销状态和用户状态。
     */

    @Query("""
            select k.* from access_api_key k
            join users u on u.id=k.user_id
            where k.key_hash=:keyHash
            and k.revoke_time is null
            and (k.expire_time is null or k.expire_time > :now)
            and u.status = 1
            """)
    Optional<AccessApiKeyDO> findActiveByKeyHash(
            @Param("keyHash") String keyHash,
            @Param("now") OffsetDateTime now);
}
