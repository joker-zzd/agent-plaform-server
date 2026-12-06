package com.agent.platform.billing.repository;

import com.agent.platform.billing.domain.QuotaLedgerDO;
import org.springframework.data.repository.CrudRepository;

/**
 * 持久化额度预占、结算和释放流水
 */
public interface QuotaLedgerRepository extends CrudRepository<QuotaLedgerDO, Long> {
}
