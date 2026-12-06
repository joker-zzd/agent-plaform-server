package com.agent.platform.billing.service;

import com.agent.platform.billing.domain.QuotaAccountDO;

import java.util.Optional;

/**
 * 额度服务
 */
public interface QuotaService {

    /**
     * 获取带行锁的额度账户
     */
    Optional<QuotaAccountDO> lockAccount(Long userId);

    /**
     * 将可用点数转入预占额度
     */
    void reserve(QuotaAccountDO accountDO, Long invocationId, Long units);

    /**
     * 扣除已经预占的点数
     */
    void settle(QuotaAccountDO accountDO, Long invocationId, Long units);

    /**
     * 将已经预占的点数退回可用额度
     */
    void release(QuotaAccountDO accountDO, Long invocationId, Long units);
}
