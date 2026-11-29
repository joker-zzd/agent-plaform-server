package com.agent.platform.user.domain;

import lombok.Data;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

/**
 * 平台用户账户的数据库实体，供登录认证、充值和调用记录关联。
 */
@Data
@Table("users")
public class UserDO {

    /** 用户 ID。 */
    @Id
    private Long id;

    /** 邮箱（忽略大小写后唯一）。 */
    private String email;

    /** 密码哈希值（未设置密码时为空）。 */
    @ToString.Exclude
    private String passwordHash;

    /** 用户显示名称。 */
    private String displayName;

    /** 0 待激活，1 正常，2 停用，3 注销申请中，4 已注销。 */
    private Short status;

    /** 邮箱验证通过时间。 */
    private OffsetDateTime emailVerifiedTime;

    /** 最近登录时间。 */
    private OffsetDateTime lastLoginTime;

    /** 最近一次注销申请时间。 */
    private OffsetDateTime cancelRequestTime;

    /** 注销完成时间。 */
    private OffsetDateTime cancelTime;

    /** 创建时间。 */
    private OffsetDateTime createTime;

    /** 更新时间。 */
    private OffsetDateTime updateTime;
}
