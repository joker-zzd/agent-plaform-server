package com.agent.platform.agent.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * REST 和 MCP 共同使用的 AI 能力及其固定扣点规则。
 */
@Data
@Table("ai_capability")
public class AiCapabilityDO {

    /** 能力 ID。 */
    @Id
    private Long id;

    /** 能力编码（唯一）。 */
    private String code;

    /** 能力名称。 */
    private String name;

    /** 单次成功调用扣除的点数。 */
    private Long unitCost;

    /** 是否启用调用。 */
    private Boolean enabled;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;
}
