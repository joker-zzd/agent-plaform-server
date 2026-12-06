package com.agent.platform.model.exception;

import com.agent.platform.model.enums.ModelFailReasonEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "表达可以安全映射到 HTTP 响应的模型调用失败。 ")
public class ModelCallException extends RuntimeException {

    private final ModelFailReasonEnum reason;

    public ModelCallException(ModelFailReasonEnum reason) {
        super(reason.getDesc());
        this.reason = reason;
    }
}
