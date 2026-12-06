package com.agent.platform.agent.service.impl;

import com.agent.platform.access.domain.AccessApiKeyDO;
import com.agent.platform.access.service.AccessApiKeyService;
import com.agent.platform.agent.domain.AiCapabilityDO;
import com.agent.platform.agent.domain.AiInvocationDO;
import com.agent.platform.agent.constants.AiInvocationConstants;
import com.agent.platform.agent.enums.AiInvocationChannel;
import com.agent.platform.agent.enums.AiInvocationStatus;
import com.agent.platform.billing.exception.AiInvocationException;
import com.agent.platform.billing.enums.AiInvocationFailReasonEnum;
import com.agent.platform.agent.repository.AiCapabilityRepository;
import com.agent.platform.agent.repository.AiInvocationRepository;
import com.agent.platform.agent.service.AiInvocationService;
import com.agent.platform.billing.domain.QuotaAccountDO;
import com.agent.platform.billing.service.QuotaService;
import com.agent.platform.model.domain.response.ModelResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

/**
 * 在短事务中一起推进调用状态和账户余额，供模型调用前后使用。
 */
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
public class AiInvocationServiceImpl implements AiInvocationService {


    private final AccessApiKeyService accessApiKeyService;
    private final AiCapabilityRepository aiCapabilityRepository;
    private final AiInvocationRepository aiInvocationRepository;
    private final QuotaService quotaService;

    /**
     * 在同一事务内创建已预占的调用记录和额度流水。
     */
    @Override
    public long reserve(String authorization, String capabilityCode, String idempotencyKey, String requestHash) {
        AccessApiKeyDO apiKey = accessApiKeyService.authenticate(authorization)
                .orElseThrow(() -> new AiInvocationException(AiInvocationFailReasonEnum.INVALID_API_KEY, "平台 API Key 无效或已失效"));
        validateIdempotencyKey(idempotencyKey);

        AiCapabilityDO capability = aiCapabilityRepository.findByCodeAndEnabledTrue(capabilityCode)
                .filter(item -> item.getUnitCost() != null && item.getUnitCost() > 0)
                .orElseThrow(() -> new AiInvocationException(AiInvocationFailReasonEnum.CAPABILITY_UNAVAILABLE, "当前能力未启用或报价无效"));

        long userId = apiKey.getUserId();
        QuotaAccountDO account = quotaService.lockAccount(userId)
                .orElseThrow(() -> new AiInvocationException(AiInvocationFailReasonEnum.INSUFFICIENT_QUOTA, "额度账户尚未开通"));

        aiInvocationRepository.findByUserIdAndCapabilityIdAndIdempotencyKey(userId, capability.getId(), idempotencyKey)
                .ifPresent(existing -> rejectDuplicate(existing, requestHash));

        long units = capability.getUnitCost();
        if (account.getAvailableUnits() < units) {
            throw new AiInvocationException(AiInvocationFailReasonEnum.INSUFFICIENT_QUOTA, "可用额度不足");
        }

        OffsetDateTime now = OffsetDateTime.now();
        AiInvocationDO invocation = new AiInvocationDO();
        invocation.setUserId(userId);
        invocation.setApiKeyId(apiKey.getId());
        invocation.setCapabilityId(capability.getId());
        invocation.setChannel(AiInvocationChannel.REST.getCode());
        invocation.setIdempotencyKey(idempotencyKey);
        invocation.setRequestHash(requestHash);
        invocation.setQuotedUnits(units);
        invocation.setChargedUnits(0L);
        invocation.setStatus(AiInvocationStatus.RESERVED.getCode());
        invocation.setCreateTime(now);
        invocation.setUpdateTime(now);
        invocation.setReserveTime(now);

        long invocationId = aiInvocationRepository.save(invocation).getId();
        quotaService.reserve(account, invocationId, units);
        return invocationId;
    }

    /**
     * 同一事务内结算点数并保存供应商响应与 Token。
     */
    @Override
    public void recordUsage(Long invocationId, ModelResponse response) {
        // 等到账户锁后再读状态，避免另一个事务已完成结算或释放。
        AiInvocationDO initial = findInvocation(invocationId);
        QuotaAccountDO account = lockExistingAccount(initial.getUserId());
        AiInvocationDO invocation = findInvocation(invocationId);
        if (invocation.getStatus() == AiInvocationStatus.SUCCEEDED.getCode()) {
            return;
        }
        requireReserved(invocation);

        quotaService.settle(account, invocationId, invocation.getQuotedUnits());
        invocation.setProviderCode(response.getProviderCode());
        invocation.setModelKey(response.getModelKey());
        invocation.setRequestedModelId(response.getRequestedModelId());
        invocation.setActualModelId(response.getActualModelId());
        invocation.setProviderResponseId(response.getProviderResponseId());
        invocation.setInputTokens(response.getInputTokens());
        invocation.setOutputTokens(response.getOutputTokens());
        invocation.setTotalTokens(response.getTotalToken());
        invocation.setChargedUnits(invocation.getQuotedUnits());
        finish(invocation, AiInvocationStatus.SUCCEEDED.getCode(), null);
    }

    /**
     * 同一事务内释放点数并保存失败状态。
     */
    @Override
    public void fail(long invocationId, String errorCode) {
        // 等到账户锁后再读状态，避免另一个事务已完成结算或释放。
        AiInvocationDO initial = findInvocation(invocationId);
        QuotaAccountDO account = lockExistingAccount(initial.getUserId());
        AiInvocationDO invocation = findInvocation(invocationId);
        if (invocation.getStatus() == AiInvocationStatus.FAILED.getCode()) {
            return;
        }
        requireReserved(invocation);

        quotaService.release(account, invocationId, invocation.getQuotedUnits());
        finish(invocation, AiInvocationStatus.FAILED.getCode(), errorCode);
    }

    private AiInvocationDO findInvocation(long invocationId) {
        return aiInvocationRepository.findById(invocationId)
                .orElseThrow(() -> new IllegalStateException("调用记录不存在，ID=" + invocationId));
    }

    private QuotaAccountDO lockExistingAccount(long userId) {
        return quotaService.lockAccount(userId)
                .orElseThrow(() -> new IllegalStateException("调用关联的额度账户不存在"));
    }

    private void requireReserved(AiInvocationDO invocation) {
        if (invocation.getStatus() != AiInvocationStatus.RESERVED.getCode()) {
            throw new IllegalStateException("调用状态不允许结算或释放，ID=" + invocation.getId());
        }
    }

    private void finish(AiInvocationDO invocation, short status, String errorCode) {
        OffsetDateTime now = OffsetDateTime.now();
        invocation.setStatus(status);
        invocation.setErrorCode(errorCode);
        invocation.setUpdateTime(now);
        invocation.setFinishTime(now);
        aiInvocationRepository.save(invocation);
    }

    private void validateIdempotencyKey(String key) {
        if (key == null || key.isEmpty() || key.length() > AiInvocationConstants.MAX_IDEMPOTENCY_KEY_LENGTH
                || key.chars().anyMatch(ch -> ch < '!' || ch > '~')) {
            throw new AiInvocationException(AiInvocationFailReasonEnum.INVALID_IDEMPOTENCY_KEY,
                    "Idempotency-Key 必须是 1 到 128 个可见 ASCII 字符");
        }
    }

    private void rejectDuplicate(AiInvocationDO invocation, String requestHash) {
        if (!invocation.getRequestHash().equals(requestHash)) {
            throw new AiInvocationException(AiInvocationFailReasonEnum.IDEMPOTENCY_CONFLICT, "幂等键已用于不同的请求");
        }
        throw new AiInvocationException(AiInvocationFailReasonEnum.INVOCATION_ALREADY_EXISTS,
                "此请求已登记，调用记录 ID=" + invocation.getId() + "，状态=" + invocation.getStatus());
    }
}
