package com.agent.platform.agent.controller;

import com.agent.platform.agent.constants.AiInvocationConstants;
import com.agent.platform.agent.domain.request.ProductMarketingTextRequest;
import com.agent.platform.agent.domain.response.ProductMarketingTextResponse;
import com.agent.platform.agent.service.ProductMarketingTextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供需要平台 API Key 与额度的商品文案生成接口。
 */
@RestController
@RequestMapping("/api/v1/product-marketing-text")
@RequiredArgsConstructor
@Tag(name = "商品文案")
@SecurityScheme(name = AiInvocationConstants.PLATFORM_API_KEY_SECURITY_SCHEME, type = SecuritySchemeType.HTTP, scheme = "bearer",
        description = "调用本平台时使用的平台 API Key")
public class ProductMarketingTextController {

    private final ProductMarketingTextService productMarketingTextService;

    @Operation(summary = "生成商品文案", description = "使用平台额度生成一句商品文案",
            security = @SecurityRequirement(name = AiInvocationConstants.PLATFORM_API_KEY_SECURITY_SCHEME))
    @ApiResponse(responseCode = "200", description = "文案生成并结算成功")
    @ApiResponse(responseCode = "400", description = "请求体或幂等键不符合要求")
    @ApiResponse(responseCode = "401", description = "平台 API Key 无效")
    @ApiResponse(responseCode = "402", description = "可用额度不足")
    @ApiResponse(responseCode = "409", description = "请求已登记或幂等键冲突")
    @ApiResponse(responseCode = "502", description = "上游模型调用失败")
    @ApiResponse(responseCode = "503", description = "业务能力或模型服务暂不可用")
    @PostMapping("/generate")
    public ProductMarketingTextResponse generate(
            @Valid @RequestBody ProductMarketingTextRequest request,
            @Parameter(hidden = true)
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @Parameter(description = "本次请求的唯一键，建议使用 UUID", required = true)
            @RequestHeader(name = AiInvocationConstants.IDEMPOTENCY_KEY_HEADER, required = false) String idempotencyKey) {
        return productMarketingTextService.generate(request, authorization, idempotencyKey);
    }
}
