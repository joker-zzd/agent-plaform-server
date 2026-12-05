package com.agent.platform.model.domain.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "承载业务规则和本次模型调用的输入")
public class ModelRequest {

    @Schema(description = "生成规则")
    private  String systemPrompt;

    @Schema(description = "本次调用提交给模型的业务数据")
    private String userPrompt;
}
