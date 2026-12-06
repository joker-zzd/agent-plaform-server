package com.agent.platform.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ModelFailReasonEnum {

    MODEL_NOT_CONFIGURED("MODEL_NOT_CONFIGURED", "模型未配置"),
    UPSTREAM_UNAVAILABLE("UPSTREAM_UNAVAILABLE", "上游服务不可用"),
    UPSTREAM_ERROR("UPSTREAM_ERROR", "上游服务异常"),
    INVALID_RESPONSE("INVALID_RESPONSE", "上游返回结果无效");

    private final String code;
    private final String desc;
}
