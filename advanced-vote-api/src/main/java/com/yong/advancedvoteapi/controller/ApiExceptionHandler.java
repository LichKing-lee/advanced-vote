package com.yong.advancedvoteapi.controller;

import com.yong.advancedvote.core.exception.AdvancedException;
import com.yong.advancedvote.core.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse handle(AdvancedException exception) {
        switch (exception.getLogLevel()) {
            case WARN -> log.warn("{}: {}", exception.getClass().getSimpleName(), exception.getLogMessage());
            case ERROR -> log.error(exception.getLogMessage(), exception);
        }
        return ErrorResponse.of(exception.getErrorCode(), exception.getUserMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse handle(HttpMessageNotReadableException exception) {
        log.warn("읽을 수 없는 요청: {}", exception.getMessage());
        return ErrorResponse.of(ErrorCode.DEFAULT, "요청 형식이 올바르지 않습니다.");
    }
}
