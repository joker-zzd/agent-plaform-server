package com.agent.platform.agent.domain;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 一次 AI 业务调用的执行状态、幂等信息和扣点结果。
 */
@Data
@Table("ai_invocation")
public class AiInvocationDO {

    /** 调用记录 ID。 */
    @Id
    private Long id;

    /** 调用用户 ID（扣费账户所属用户）。 */
    private Long userId;

    /** REST 调用使用的 API 密钥 ID，MCP 调用时为空。 */
    private Long apiKeyId;

    /** 能力 ID。 */
    private Long capabilityId;

    /** 调用入口。1 表示 REST，2 表示 MCP。 */
    private Short channel;

    /** 幂等键（同一用户及能力下唯一）。 */
    private String idempotencyKey;

    /** 请求哈希值（用于识别幂等键是否被不同请求复用）。 */
    private String requestHash;

    /** 调用时确定的应扣点数。 */
    private Long quotedUnits;

    /** 实际扣除点数。 */
    private Long chargedUnits;

    /** 0 待处理，1 已预占，2 成功，3 失败。 */
    private Short status;

    /** 失败错误码。 */
    private String errorCode;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;

    /** 额度预占成功时间。 */
    private OffsetDateTime reserveTime;

    /** 调用结束时间（达到最终状态）。 */
    private OffsetDateTime finishTime;

    /** 上游报告的输入 Token 数，未报告时为空。 */
    private Integer inputTokens;

    /** 上游报告的输出 Token 数，未报告时为空。 */
    private Integer outputTokens;

    /** 上游报告的总 Token 数，未报告时为空。 */
    private Integer totalTokens;

    /** 用于对照供应商调用记录的响应 ID。 */
    private String providerResponseId;

    /** 发起本次模型请求的供应商编号。 */
    private String providerCode;

    /** 调用时选定的平台模型编号。 */
    private String modelKey;

    /** 请求时发给供应商的模型 ID。 */
    private String requestedModelId;

    /** 供应商实际报告的模型 ID，未报告时为空。 */
    private String actualModelId;
}
