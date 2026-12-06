package com.agent.platform.billing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 额度流水事件类型
 */
@Getter
@AllArgsConstructor
public enum BillingQuotaedgerEnum {


    /**
     * 1 充值，2 预占，3 结算，4 释放
     */
    RECHARGE(1, "充值"),
    RESERVE(2, "预占"),
    SETTLE(3, "结算"),
    RELEASE(4, "释放");
    private final Integer code;
    private final String desc;
}
