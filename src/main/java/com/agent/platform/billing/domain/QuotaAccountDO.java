package com.agent.platform.billing.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 用户的可用额度和执行中调用预占的额度。
 */
@Data
@Table("billing_quota_account")
public class QuotaAccountDO {

    /** 额度账户主键，与用户主键相同，由注册流程赋值。 */
    @Id
    private Long userId;

    /** 可用点数。 */
    private Long availableUnits;

    /** 已预占点数。 */
    private Long reservedUnits;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;
}
