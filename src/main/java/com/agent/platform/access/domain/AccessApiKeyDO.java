package com.agent.platform.access.domain;

import lombok.Data;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 开放 REST API 的访问凭证实体，保存用于识别和校验的密钥信息。
 */
@Data
@Table("access_api_key")
public class AccessApiKeyDO {

    /** API 密钥 ID。 */
    @Id
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** API 密钥名称。 */
    private String name;

    /** 密钥展示前缀（非秘密部分）。 */
    private String keyPrefix;

    /** 用于身份校验的哈希值，原始密钥由调用方保管。 */
    @ToString.Exclude
    private String keyHash;

    /** 过期时间（为空表示无预设过期时间）。 */
    private OffsetDateTime expireTime;

    /** 撤销时间（为空表示未撤销）。 */
    private OffsetDateTime revokeTime;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;
}
