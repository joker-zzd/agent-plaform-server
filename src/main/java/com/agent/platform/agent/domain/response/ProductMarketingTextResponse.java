package com.agent.platform.agent.domain.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "商品文案生成结果")
public class ProductMarketingTextResponse {

    @Schema(description = "生成的商品文案")
    private String content;
}
