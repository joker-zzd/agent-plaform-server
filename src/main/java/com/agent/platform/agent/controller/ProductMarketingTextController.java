package com.agent.platform.agent.controller;

import com.agent.platform.agent.domain.request.ProductMarketingTextRequest;
import com.agent.platform.agent.domain.response.ProductMarketingTextResponse;
import com.agent.platform.agent.service.ProductMarketingTextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供商品文案生成的 HTTP 入口，校验请求后交由业务服务处理。
 */
@RestController
@RequestMapping("/api/v1/product-marketing-text")
@RequiredArgsConstructor
@Tag(name = "商品文案")
public class ProductMarketingTextController {

    private final ProductMarketingTextService productMarketingTextService;

    @Operation(summary = "生成商品文案", description = "接收商品名称、卖点和目标语言，返回商品文案。")
    @PostMapping("/generate")
    public ProductMarketingTextResponse generate(@Valid @RequestBody ProductMarketingTextRequest request) {
        return productMarketingTextService.generate(request);
    }
}
