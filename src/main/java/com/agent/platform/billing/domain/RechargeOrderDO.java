package com.agent.platform.billing.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 充值订单及下单时确定的金额和额度快照。
 */
@Data
@Table("billing_recharge_order")
public class RechargeOrderDO {

    /** 订单 ID。 */
    @Id
    private Long id;

    /** 商户订单号（唯一）。 */
    private String orderNo;

    /** 充值到账的额度账户，其主键为用户 ID。 */
    private Long userId;

    /** 套餐 ID。 */
    private Long packageId;

    /** 下单金额（单位：分）。 */
    private Long amountCent;

    /** 下单时约定发放的点数。 */
    private Long quotaUnits;

    /** 0 待支付，1 已支付，2 已关闭。 */
    private Short status;

    /** 支付宝交易号。 */
    private String alipayTradeNo;

    /** 支付完成时间。 */
    private OffsetDateTime payTime;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;
}
