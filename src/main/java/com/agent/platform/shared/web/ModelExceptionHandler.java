package com.agent.platform.shared.web;

import com.agent.platform.model.exception.ModelCallException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将模型调用异常转换为调用方可处理的 HTTP 错误
 */
@RestControllerAdvice
public class ModelExceptionHandler {

    /**
     * 返回与平台失败类型对应的 HTTP 状态和错误码
     */
    @ExceptionHandler(ModelCallException.class)
    public ProblemDetail handle(ModelCallException exception) {
        HttpStatus httpStatus = switch (exception.getReason()) {
            case MODEL_NOT_CONFIGURED, UPSTREAM_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case UPSTREAM_ERROR, INVALID_RESPONSE -> HttpStatus.BAD_GATEWAY;
        };
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(httpStatus, exception.getMessage());
        problem.setTitle("模型调用失败");
        problem.setProperty("code", exception.getReason().getCode());
        return problem;
    }
}
