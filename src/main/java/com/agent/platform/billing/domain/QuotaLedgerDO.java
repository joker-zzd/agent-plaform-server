package com.agent.platform.billing.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 仅追加的额度流水，用于追踪及核对每次额度变动。
 */
@Data
@Table("billing_quota_ledger")
public class QuotaLedgerDO {

    /** 流水 ID。 */
    @Id
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 1 充值，2 预占，3 结算，4 释放。 */
    private Short eventType;

    /** 充值流水关联的订单 ID，调用流水中为空。 */
    private Long rechargeOrderId;

    /** 调用流水关联的调用记录 ID，充值流水中为空。 */
    private Long invocationId;

    /** 可用点数变动量（正数增加，负数减少）。 */
    private Long availableDelta;

    /** 预占点数变动量（正数增加，负数减少）。 */
    private Long reservedDelta;

    /** 入账时间。 */
    private OffsetDateTime createTime;
}
