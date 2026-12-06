package com.agent.platform.agent.repository;

import com.agent.platform.agent.domain.AiCapabilityDO;
import org.springframework.data.repository.Repository;

import java.util.Optional;

/**
 * 读取已启用的 AI 能力及其固定扣点规则
 */
public interface AiCapabilityRepository extends Repository<AiCapabilityDO, Long> {

    /**
     * 使用派生查询按能力编号查找启用配置。
     */
    Optional<AiCapabilityDO> findByCodeAndEnabledTrue(String code);
}