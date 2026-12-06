package com.agent.platform.shared.web;

import com.agent.platform.billing.exception.AiInvocationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 向开放 API 调用方返回一致的调用前置校验错误。
 */
@RestControllerAdvice
public class AiInvocationExceptionHandler {

    /**
     * 映射调用错误并为认证失败提供 Bearer challenge。
     */
    @ExceptionHandler(AiInvocationException.class)
    public ResponseEntity<ProblemDetail> handle(AiInvocationException exception) {
        HttpStatus status = switch (exception.getReason()) {
            case INVALID_API_KEY -> HttpStatus.UNAUTHORIZED;
            case INVALID_IDEMPOTENCY_KEY -> HttpStatus.BAD_REQUEST;
            case CAPABILITY_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case INSUFFICIENT_QUOTA -> HttpStatus.PAYMENT_REQUIRED;
            case IDEMPOTENCY_CONFLICT, INVOCATION_ALREADY_EXISTS -> HttpStatus.CONFLICT;
        };

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
        problem.setProperty("code", exception.getReason().getCode());
        var response = ResponseEntity.status(status);
        if (status == HttpStatus.UNAUTHORIZED) {
            response.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        return response.body(problem);
    }
}
