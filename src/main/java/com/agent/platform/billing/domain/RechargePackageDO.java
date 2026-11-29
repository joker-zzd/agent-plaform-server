package com.agent.platform.billing.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 开发者控制台展示并销售的充值套餐。
 */
@Data
@Table("billing_recharge_package")
public class RechargePackageDO {

    /** 套餐 ID。 */
    @Id
    private Long id;

    /** 套餐编码（唯一）。 */
    private String code;

    /** 套餐名称。 */
    private String name;

    /** 套餐价格（单位：分）。 */
    private Long priceCent;

    /** 套餐包含的点数。 */
    private Long quotaUnits;

    /** 是否允许购买。 */
    private Boolean enabled;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;
}
