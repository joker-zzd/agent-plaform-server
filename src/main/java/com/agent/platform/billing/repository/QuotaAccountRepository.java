package com.agent.platform.billing.repository;

import com.agent.platform.billing.domain.QuotaAccountDO;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * 额度账户仓库服务
 */
public interface QuotaAccountRepository extends CrudRepository<QuotaAccountDO, Long> {

    /**
     * 锁定用户的额度账户，串行化同一账户的扣点操作。
     */
    @Query("select * from billing_quota_account where user_id = :userId for update")
    Optional<QuotaAccountDO> findByUserIdForUpdate(@Param("userId") Long userId);
}
