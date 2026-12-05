package com.agent.platform.agent.domain.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "商品文案生成请求")
public class ProductMarketingTextRequest {

    @NotBlank(message = "商品名称不能为空")
    @Schema(description = "商品名称")
    private String productName;

    @NotEmpty(message = "请至少填写一条商品卖点")
    @Schema(description = "已确认的商品卖点")
    private List<@NotBlank(message = "商品卖点不能为空") String> sellingPoints;

    @NotBlank(message = "目标语言不能为空")
    @Schema(description = "生成文案使用的语言", example = "中文")
    private String targetLanguage;
}
