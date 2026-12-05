package com.agent.platform.model.domain.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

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
}
