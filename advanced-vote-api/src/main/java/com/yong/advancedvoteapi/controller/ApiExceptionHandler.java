package com.yong.advancedvoteapi.controller;

import com.yong.advancedvote.core.exception.AdvancedException;
import com.yong.advancedvote.core.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse handle(AdvancedException exception) {
        switch (exception.getLogLevel()) {
            case WARN -> log.warn(exception.getLogMessage(), exception);
            case ERROR -> log.error(exception.getLogMessage(), exception);
        }
        return ErrorResponse.of(exception.getErrorCode(), exception.getUserMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    ErrorResponse handle(Exception exception) {
        return serverError(exception);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErrorResponse response = status.is4xxClientError() ? clientError(exception) : serverError(exception);
        return ResponseEntity.status(status).headers(headers).body(response);
    }

    private ErrorResponse clientError(Exception exception) {
        log.warn(exception.getMessage(), exception);
        return ErrorResponse.of(ErrorCode.DEFAULT, "요청이 올바르지 않습니다.");
    }

    private ErrorResponse serverError(Exception exception) {
        log.error(exception.getMessage(), exception);
        return ErrorResponse.of(ErrorCode.DEFAULT, "에러가 발생했습니다.");
    }
}
