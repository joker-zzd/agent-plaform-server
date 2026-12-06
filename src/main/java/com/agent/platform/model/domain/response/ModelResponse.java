package com.agent.platform.model.domain.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/** 返回统一的模型响应和本次调用实际使用的路由信息。 */
@Data
@AllArgsConstructor
public class ModelResponse {

    @Schema(description = "模型返回内容")
    private String content;

    @Schema(description = "上游响应 ID，用于对照供应商调用记录")
    private String providerResponseId;

    @Schema(description = "输入token")
    private Integer inputTokens;

    @Schema(description = "输出token")
    private Integer outputTokens;

    @Schema(description = "总token")
    private Integer totalToken;

    @Schema(description = "本次调用使用的供应商编号")
    private String providerCode;

    @Schema(description = "本次调用使用的平台模型编号")
    private String modelKey;

    @Schema(description = "请求时传给供应商的模型 ID")
    private String requestedModelId;

    @Schema(description = "供应商响应中报告的模型 ID，未报告时为空")
    private String actualModelId;
}
