package com.agent.platform.agent.service;

import com.agent.platform.agent.domain.request.ProductMarketingTextRequest;
import com.agent.platform.agent.domain.response.ProductMarketingTextResponse;

/**
 * 提供商品文案生成能力
 */
public interface ProductMarketingTextService {

    /**
     * 生成商品文案
     */
    ProductMarketingTextResponse generate(ProductMarketingTextRequest request, String authorization, String idempotencyKey);

}
