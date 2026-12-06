package com.agent.platform.billing.service.impl;

import com.agent.platform.billing.domain.QuotaAccountDO;
import com.agent.platform.billing.domain.QuotaLedgerDO;
import com.agent.platform.billing.enums.BillingQuotaedgerEnum;
import com.agent.platform.billing.repository.QuotaAccountRepository;
import com.agent.platform.billing.repository.QuotaLedgerRepository;
import com.agent.platform.billing.service.QuotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * 在调用记录事务内同步保存账户余额与额度流水。
 */
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class QuotaServiceImpl implements QuotaService {

    private final QuotaAccountRepository quotaAccountRepository;
    private final QuotaLedgerRepository quotaLedgerRepository;

    /**
     * 获取当前事务持有行锁的账户
     */
    @Override
    public Optional<QuotaAccountDO> lockAccount(Long userId) {
        return quotaAccountRepository.findByUserIdForUpdate(userId);
    }

    /**
     * 将可用点数转入预占额度。
     */
    @Override
    public void reserve(QuotaAccountDO accountDO, Long invocationId, Long units) {
        apply(accountDO, invocationId, BillingQuotaedgerEnum.RESERVE.getCode().shortValue(), -units, units);
    }

    /**
     * 扣除已预占的点数。
     */
    @Override
    public void settle(QuotaAccountDO accountDO, Long invocationId, Long units) {
        apply(accountDO, invocationId, BillingQuotaedgerEnum.SETTLE.getCode().shortValue(), 0L, -units);
    }

    /**
     * 将预占点数退回可用额度。
     */

    @Override
    public void release(QuotaAccountDO accountDO, Long invocationId, Long units) {
        apply(accountDO, invocationId, BillingQuotaedgerEnum.RELEASE.getCode().shortValue(), units, -units);

    }

    private void apply(QuotaAccountDO accountDO, Long invocationId, short eventType, long availableDelta, long reservedDelta) {
        long availableUnits = Math.addExact(accountDO.getAvailableUnits(), availableDelta);
        long reservedUnits = Math.addExact(accountDO.getReservedUnits(), reservedDelta);

        if (availableUnits < 0 || reservedUnits < 0) {
            throw new IllegalStateException("额度账户余额与调用状态不一致");
        }

        OffsetDateTime now = OffsetDateTime.now();
        accountDO.setAvailableUnits(availableUnits);
        accountDO.setReservedUnits(reservedUnits);
        accountDO.setUpdateTime(now);
        quotaAccountRepository.save(accountDO);

        QuotaLedgerDO ledger = new QuotaLedgerDO();
        ledger.setUserId(accountDO.getUserId());
        ledger.setEventType(eventType);
        ledger.setInvocationId(invocationId);
        ledger.setAvailableDelta(availableDelta);
        ledger.setReservedDelta(reservedDelta);
        ledger.setCreateTime(now);
        quotaLedgerRepository.save(ledger);
    }

}
